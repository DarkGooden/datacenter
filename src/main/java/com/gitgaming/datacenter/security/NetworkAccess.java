package com.gitgaming.datacenter.security;

import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Who may use a network: its owner (the player who placed the controller) and the members the owner added.
 * A network without an owner (built before 0.6.1 or placed by a command) is open to everyone until someone claims it.
 */
public final class NetworkAccess {
    public static final int MAX_MEMBERS = 32;

    @Nullable
    private UUID owner;
    private String ownerName = "";
    /** Member id → last known name, in the order they were added. */
    private final Map<UUID, String> members = new LinkedHashMap<>();

    public boolean hasOwner() {
        return owner != null;
    }

    @Nullable
    public UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    public Map<UUID, String> members() {
        return Collections.unmodifiableMap(members);
    }

    public List<String> memberNames() {
        return List.copyOf(members.values());
    }

    public void setOwner(@Nullable UUID id, String name) {
        owner = id;
        ownerName = id == null ? "" : name;
        if (id != null) members.remove(id);
    }

    public boolean isOwner(UUID id) {
        return id.equals(owner);
    }

    /** Owner or member, or anyone if the network has no owner. */
    public boolean canAccess(UUID id) {
        return owner == null || owner.equals(id) || members.containsKey(id);
    }

    /** @return false if the player is the owner, already a member, or the list is full */
    public boolean addMember(UUID id, String name) {
        if (id.equals(owner) || members.containsKey(id) || members.size() >= MAX_MEMBERS) return false;
        members.put(id, name);
        return true;
    }

    public boolean removeMember(UUID id) {
        return members.remove(id) != null;
    }

    /** Removes a member by name, ignoring case; returns the removed id or null. */
    @Nullable
    public UUID removeMember(String name) {
        for (var e : members.entrySet()) {
            if (e.getValue().equalsIgnoreCase(name)) {
                UUID id = e.getKey();
                members.remove(id);
                return id;
            }
        }
        return null;
    }

    /** Keeps the stored names up to date when players rename. */
    public boolean rename(UUID id, String name) {
        if (id.equals(owner) && !name.equals(ownerName)) {
            ownerName = name;
            return true;
        }
        String old = members.get(id);
        if (old != null && !old.equals(name)) {
            members.put(id, name);
            return true;
        }
        return false;
    }

    /** Replaces everything, e.g. when loading a saved controller. */
    public void restore(@Nullable UUID id, String name, Map<UUID, String> list) {
        members.clear();
        owner = id;
        ownerName = id == null ? "" : name;
        for (var e : list.entrySet()) {
            if (members.size() >= MAX_MEMBERS) break;
            if (!e.getKey().equals(owner)) members.put(e.getKey(), e.getValue());
        }
    }
}
