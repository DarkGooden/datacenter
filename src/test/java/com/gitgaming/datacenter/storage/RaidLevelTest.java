package com.gitgaming.datacenter.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidLevelTest {
    @Test
    void membersNeedTheMinimumAndRaid10NeedsPairs() {
        assertEquals(0, RaidLevel.RAID5.members(2));
        assertEquals(3, RaidLevel.RAID5.members(3));
        assertEquals(0, RaidLevel.RAID10.members(3));
        assertEquals(4, RaidLevel.RAID10.members(5));
        assertEquals(12, RaidLevel.RAID0.members(12));
    }

    @Test
    void usableCapacity() {
        assertEquals(12, RaidLevel.RAID0.dataDrives(12));
        assertEquals(1, RaidLevel.RAID1.dataDrives(4));
        assertEquals(11, RaidLevel.RAID5.dataDrives(12));
        assertEquals(10, RaidLevel.RAID6.dataDrives(12));
        assertEquals(6, RaidLevel.RAID10.dataDrives(12));
    }

    @Test
    void raid0DiesWithOneDrive() {
        assertTrue(RaidLevel.RAID0.readable(4, 0));
        assertFalse(RaidLevel.RAID0.readable(4, 0b0100));
    }

    @Test
    void raid1SurvivesAllButOne() {
        assertTrue(RaidLevel.RAID1.readable(3, 0b011));
        assertFalse(RaidLevel.RAID1.readable(3, 0b111));
    }

    @Test
    void parityLevelsSurviveOneAndTwo() {
        assertTrue(RaidLevel.RAID5.readable(4, 0b0010));
        assertFalse(RaidLevel.RAID5.readable(4, 0b0110));
        assertTrue(RaidLevel.RAID6.readable(5, 0b10001));
        assertFalse(RaidLevel.RAID6.readable(5, 0b10101));
    }

    @Test
    void raid10SurvivesOneDrivePerPair() {
        assertTrue(RaidLevel.RAID10.readable(4, 0b0101));  // one of each pair
        assertTrue(RaidLevel.RAID10.readable(4, 0b1001));
        assertFalse(RaidLevel.RAID10.readable(4, 0b0011)); // a whole pair
        assertFalse(RaidLevel.RAID10.readable(6, 0b110000));
    }

    @Test
    void parityWritesAreSlowerThanStriping() {
        assertTrue(RaidLevel.RAID5.writeDrives(8) < RaidLevel.RAID0.writeDrives(8));
        assertTrue(RaidLevel.RAID6.writeDrives(12) < RaidLevel.RAID5.writeDrives(12));
        assertEquals(1.0, RaidLevel.RAID5.writeDrives(3));
    }

    @Test
    void cyclingAndLookup() {
        RaidLevel l = RaidLevel.RAID0;
        for (int i = 0; i < RaidLevel.values().length; i++) l = l.next();
        assertEquals(RaidLevel.RAID0, l);
        assertEquals(RaidLevel.RAID5, RaidLevel.byId(99));
        assertEquals(RaidLevel.RAID1, RaidLevel.byId(1));
    }

    @Test
    void lunMasks() {
        assertTrue(StorageProvider.visible(3, 0b1000));
        assertFalse(StorageProvider.visible(3, 0b0100));
        assertFalse(StorageProvider.visible(-1, 0xFF)); // unassigned devices are invisible to mapped hosts
        assertTrue(StorageProvider.visible(-1, StorageProvider.ALL));
    }
}
