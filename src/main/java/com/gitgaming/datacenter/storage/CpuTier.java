package com.gitgaming.datacenter.storage;

/** Processor tiers. Cores set the network throughput; heat and power scale the config base values. */
public enum CpuTier {
    BASIC(8, 1.0, 1.0),
    PRO(16, 2.0, 2.0),
    EXTREME(64, 5.0, 4.0);

    private final int cores;
    private final double heatFactor;
    private final double powerFactor;

    CpuTier(int cores, double heatFactor, double powerFactor) {
        this.cores = cores;
        this.heatFactor = heatFactor;
        this.powerFactor = powerFactor;
    }

    public int cores() {
        return cores;
    }

    public double heatFactor() {
        return heatFactor;
    }

    public double powerFactor() {
        return powerFactor;
    }
}
