package com.gitgaming.datacenter.storage;

/**
 * Server form factors. Rack units decide the drive bays and PCIe slots; small chassis run hotter because they
 * have less room for airflow.
 */
public enum Chassis {
    U1("1U", 2, 0, 1.3),
    U2("2U", 4, 1, 1.0),
    U4("4U", 8, 2, 0.8);

    public final String label;
    public final int bays;
    public final int pcie;
    public final double heatFactor;

    Chassis(String label, int bays, int pcie, double heatFactor) {
        this.label = label;
        this.bays = bays;
        this.pcie = pcie;
        this.heatFactor = heatFactor;
    }
}
