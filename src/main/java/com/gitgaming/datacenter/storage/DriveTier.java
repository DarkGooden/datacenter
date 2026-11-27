package com.gitgaming.datacenter.storage;

public enum DriveTier {
    HDD(8_192, 32, 1.0, 1.0, 0xFF7C8591),
    SSD(32_768, 63, 0.6, 1.5, 0xFF2F7FE8),
    NVME(131_072, 63, 1.8, 2.5, 0xFFA947F0),
    /** LTO cartridge: only fits a tape library (cold archive). */
    TAPE(1_048_576, 255, 0.0, 0.0, 0xFF3A6EA5);

    private final long capacity;
    private final int maxTypes;
    private final double heatFactor;
    private final double powerFactor;
    private final int color;

    DriveTier(long capacity, int maxTypes, double heatFactor, double powerFactor, int color) {
        this.capacity = capacity;
        this.maxTypes = maxTypes;
        this.heatFactor = heatFactor;
        this.powerFactor = powerFactor;
        this.color = color;
    }

    public long capacity() { return capacity; }
    public int maxTypes() { return maxTypes; }
    public double heatFactor() { return heatFactor; }
    public double powerFactor() { return powerFactor; }
    /** ARGB colour of the drive face drawn inside the rack. */
    public int color() { return color; }
}
