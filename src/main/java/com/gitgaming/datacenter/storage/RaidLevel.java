package com.gitgaming.datacenter.storage;

/**
 * RAID levels of a storage array, with the real-world trade-offs: usable capacity, how many drive failures the
 * array survives, read/write speed (in "drive equivalents") and how much extra drive work (heat) a write costs.
 */
public enum RaidLevel {
    RAID0("RAID 0", 2),
    RAID1("RAID 1", 2),
    RAID5("RAID 5", 3),
    RAID6("RAID 6", 4),
    RAID10("RAID 10", 4);

    private final String label;
    private final int minDrives;

    RaidLevel(String label, int minDrives) {
        this.label = label;
        this.minDrives = minDrives;
    }

    public String label() { return label; }
    public int minDrives() { return minDrives; }

    public RaidLevel next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static RaidLevel byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : RAID5;
    }

    /** How many of {@code n} drives become members (RAID 10 needs pairs: an odd last drive stays a hot spare). */
    public int members(int n) {
        if (n < minDrives) return 0;
        return this == RAID10 ? n - (n % 2) : n;
    }

    /** Drives worth of usable space. */
    public int dataDrives(int n) {
        return switch (this) {
            case RAID0 -> n;
            case RAID1 -> 1;
            case RAID5 -> n - 1;
            case RAID6 -> n - 2;
            case RAID10 -> n / 2;
        };
    }

    /** Failures always survived (RAID 10 survives more if they hit different pairs). */
    public int tolerance(int n) {
        return switch (this) {
            case RAID0 -> 0;
            case RAID1 -> n - 1;
            case RAID5 -> 1;
            case RAID6 -> 2;
            case RAID10 -> 1;
        };
    }

    /** @param missing bit mask of member roles that are missing or rebuilding */
    public boolean readable(int n, int missing) {
        if (this == RAID10) {
            for (int r = 0; r + 1 < n; r += 2) {
                if ((missing >> r & 1) != 0 && (missing >> (r + 1) & 1) != 0) return false;
            }
            return true;
        }
        return Integer.bitCount(missing) <= tolerance(n);
    }

    public double readDrives(int n) {
        return switch (this) {
            case RAID0, RAID1, RAID10 -> n;
            case RAID5 -> n - 1;
            case RAID6 -> n - 2;
        };
    }

    /** RAID 5/6 pay the read-modify-write parity penalty (4 and 6 drive operations per small write). */
    public double writeDrives(int n) {
        return switch (this) {
            case RAID0 -> n;
            case RAID1 -> 1;
            case RAID5 -> Math.max(1.0, n / 4.0);
            case RAID6 -> Math.max(1.0, n / 6.0);
            case RAID10 -> n / 2.0;
        };
    }

    /** Activity heat multiplier of one write (mirror copies, parity updates). */
    public double writeHeat() {
        return switch (this) {
            case RAID0 -> 1.0;
            case RAID1, RAID5, RAID10 -> 2.0;
            case RAID6 -> 3.0;
        };
    }

    /** Degraded RAID 5/6 rebuild missing data from parity on every read. */
    public boolean parity() {
        return this == RAID5 || this == RAID6;
    }
}
