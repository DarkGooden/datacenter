package com.gitgaming.datacenter.company;

import com.gitgaming.datacenter.Config;

import java.util.Locale;

/**
 * How far a datacenter company has grown, by the total its customers paid: a garage start-up, then a colocation
 * provider, then a hyperscaler. The Hardware Supplier sells more at each stage, and with {@code stageGating}
 * Enterprise contracts wait for Colocation.
 */
public enum CompanyStage {
    GARAGE, COLOCATION, HYPERSCALER;

    public static CompanyStage of(long revenue) {
        if (revenue >= Config.HYPERSCALER_REVENUE.get()) return HYPERSCALER;
        if (revenue >= Config.COLOCATION_REVENUE.get()) return COLOCATION;
        return GARAGE;
    }

    /** Total paid this stage starts at. */
    public long threshold() {
        return switch (this) {
            case GARAGE -> 0;
            case COLOCATION -> Config.COLOCATION_REVENUE.get();
            case HYPERSCALER -> Config.HYPERSCALER_REVENUE.get();
        };
    }

    public CompanyStage next() {
        return this == HYPERSCALER ? null : values()[ordinal() + 1];
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "company.datacenter.stage." + id();
    }

    public static CompanyStage byId(String id) {
        for (CompanyStage s : values()) if (s.id().equals(id.trim().toLowerCase(Locale.ROOT))) return s;
        return null;
    }
}
