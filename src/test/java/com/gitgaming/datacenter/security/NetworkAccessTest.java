package com.gitgaming.datacenter.security;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Access rules; saving and loading (NBT) are checked in game by the dctest datapack. */
class NetworkAccessTest {
    private static final UUID OWNER = UUID.randomUUID(), ALICE = UUID.randomUUID(), BOB = UUID.randomUUID();

    @Test
    void withoutOwnerEveryoneMayUseTheNetwork() {
        NetworkAccess a = new NetworkAccess();
        assertFalse(a.hasOwner());
        assertTrue(a.canAccess(ALICE));
    }

    @Test
    void onlyOwnerAndMembersMayUseIt() {
        NetworkAccess a = new NetworkAccess();
        a.setOwner(OWNER, "Owner");
        assertTrue(a.canAccess(OWNER));
        assertFalse(a.canAccess(ALICE));
        assertTrue(a.addMember(ALICE, "Alice"));
        assertTrue(a.canAccess(ALICE));
        assertFalse(a.canAccess(BOB));
    }

    @Test
    void ownerAndDuplicatesAreNotAdded() {
        NetworkAccess a = new NetworkAccess();
        a.setOwner(OWNER, "Owner");
        assertFalse(a.addMember(OWNER, "Owner"));
        assertTrue(a.addMember(ALICE, "Alice"));
        assertFalse(a.addMember(ALICE, "Alice"));
        assertEquals(1, a.members().size());
    }

    @Test
    void membersAreRemovedByNameIgnoringCase() {
        NetworkAccess a = new NetworkAccess();
        a.setOwner(OWNER, "Owner");
        a.addMember(ALICE, "Alice");
        assertEquals(ALICE, a.removeMember("alice"));
        assertNull(a.removeMember("alice"));
        assertFalse(a.canAccess(ALICE));
    }

    @Test
    void memberListIsCapped() {
        NetworkAccess a = new NetworkAccess();
        a.setOwner(OWNER, "Owner");
        for (int i = 0; i < NetworkAccess.MAX_MEMBERS; i++) assertTrue(a.addMember(UUID.randomUUID(), "P" + i));
        assertFalse(a.addMember(ALICE, "Alice"));
    }

    @Test
    void newOwnerStopsBeingAMember() {
        NetworkAccess a = new NetworkAccess();
        a.setOwner(OWNER, "Owner");
        a.addMember(ALICE, "Alice");
        a.setOwner(ALICE, "Alice");
        assertTrue(a.members().isEmpty());
        assertFalse(a.canAccess(OWNER));
    }

    @Test
    void restoreDropsTheOwnerFromTheMembers() {
        NetworkAccess a = new NetworkAccess();
        a.restore(OWNER, "Owner", java.util.Map.of(OWNER, "Owner", ALICE, "Alice"));
        assertEquals(List.of("Alice"), a.memberNames());
        a.restore(null, "x", java.util.Map.of());
        assertFalse(a.hasOwner());
        assertEquals("", a.ownerName());
    }
}
