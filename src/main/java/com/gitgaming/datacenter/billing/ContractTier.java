package com.gitgaming.datacenter.billing;

import com.gitgaming.datacenter.Config;

/**
 * Customer contract tiers: how many CPU cores the customer rents, the uptime promised (SLA) and the pay per cycle.
 * STORAGE rents free storage instead of cores; BURST rents cores and now and then needs many more for a while.
 */
public enum ContractTier {
    BASIC, BUSINESS, ENTERPRISE, STORAGE, BURST;

    /** CPU cores the contract reserves on the network's compute nodes and hypervisors. */
    public int cores() {
        return switch (this) {
            case BASIC -> Config.CONTRACT_BASIC_CORES.get();
            case BUSINESS -> Config.CONTRACT_BUSINESS_CORES.get();
            case ENTERPRISE -> Config.CONTRACT_ENTERPRISE_CORES.get();
            case STORAGE -> 0;
            case BURST -> Config.CONTRACT_BURST_CORES.get();
        };
    }

    /** Extra cores during a load spike (BURST only). */
    public int spikeCores() {
        return this == BURST ? Config.CONTRACT_BURST_SPIKE_CORES.get() : 0;
    }

    /** Free storage (items; 1000 mB of a fluid count as one) the contract needs on the network (STORAGE only). */
    public long storage() {
        return this == STORAGE ? Config.CONTRACT_STORAGE_ITEMS.get() : 0;
    }

    /** Promised uptime in percent. */
    public double sla() {
        return switch (this) {
            case BASIC -> Config.CONTRACT_BASIC_SLA.get();
            case BUSINESS -> Config.CONTRACT_BUSINESS_SLA.get();
            case ENTERPRISE -> Config.CONTRACT_ENTERPRISE_SLA.get();
            case STORAGE -> Config.CONTRACT_STORAGE_SLA.get();
            case BURST -> Config.CONTRACT_BURST_SLA.get();
        };
    }

    /** Currency items paid at the end of a cycle that met the SLA. */
    public int pay() {
        return switch (this) {
            case BASIC -> Config.CONTRACT_BASIC_PAY.get();
            case BUSINESS -> Config.CONTRACT_BUSINESS_PAY.get();
            case ENTERPRISE -> Config.CONTRACT_ENTERPRISE_PAY.get();
            case STORAGE -> Config.CONTRACT_STORAGE_PAY.get();
            case BURST -> Config.CONTRACT_BURST_PAY.get();
        };
    }
}
