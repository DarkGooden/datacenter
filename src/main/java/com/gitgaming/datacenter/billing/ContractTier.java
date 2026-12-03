package com.gitgaming.datacenter.billing;

import com.gitgaming.datacenter.Config;

/** Customer contract tiers: how many CPU cores the customer rents, the uptime promised (SLA) and the pay per cycle. */
public enum ContractTier {
    BASIC, BUSINESS, ENTERPRISE;

    /** CPU cores the contract reserves on the network's compute nodes and hypervisors. */
    public int cores() {
        return switch (this) {
            case BASIC -> Config.CONTRACT_BASIC_CORES.get();
            case BUSINESS -> Config.CONTRACT_BUSINESS_CORES.get();
            case ENTERPRISE -> Config.CONTRACT_ENTERPRISE_CORES.get();
        };
    }

    /** Promised uptime in percent. */
    public double sla() {
        return switch (this) {
            case BASIC -> Config.CONTRACT_BASIC_SLA.get();
            case BUSINESS -> Config.CONTRACT_BUSINESS_SLA.get();
            case ENTERPRISE -> Config.CONTRACT_ENTERPRISE_SLA.get();
        };
    }

    /** Currency items paid at the end of a cycle that met the SLA. */
    public int pay() {
        return switch (this) {
            case BASIC -> Config.CONTRACT_BASIC_PAY.get();
            case BUSINESS -> Config.CONTRACT_BUSINESS_PAY.get();
            case ENTERPRISE -> Config.CONTRACT_ENTERPRISE_PAY.get();
        };
    }
}
