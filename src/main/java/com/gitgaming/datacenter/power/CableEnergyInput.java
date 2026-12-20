package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The face of a power cable as other mods see it: FE pushed in by a foreign generator (Powah, Create: New Age,
 * Mekanism...) is shared through the grid like a datacenter generator's output. The cable stores nothing; the
 * block the energy comes from is never a target, so storage blocks of other mods cannot ping-pong energy.
 */
public final class CableEnergyInput implements IEnergyStorage {
    /** Targets of a cable face, kept for a second: generators push every tick and a scan walks the whole grid. */
    private record Cached(long time, List<PowerGrid.Target> targets) {}
    private static final Map<String, Cached> CACHE = new HashMap<>();

    private final Level level;
    private final BlockPos pos;
    private final Direction side;

    public CableEnergyInput(Level level, BlockPos pos, Direction side) {
        this.level = level;
        this.pos = pos;
        this.side = side;
    }

    private List<PowerGrid.Target> targets() {
        String key = level.dimension().location() + "|" + pos.asLong() + "|" + side;
        long now = level.getGameTime();
        Cached c = CACHE.get(key);
        if (c == null || now - c.time() > 20 || now < c.time()) {
            BlockPos from = side == null ? null : pos.relative(side);
            List<PowerGrid.Target> t = PowerGrid.scan(level, pos, false);
            if (from != null) t.removeIf(x -> x.pos().equals(from));
            if (CACHE.size() > 4096) CACHE.clear();
            c = new Cached(now, t);
            CACHE.put(key, c);
        }
        return c.targets();
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        if (!canReceive() || amount <= 0) return 0;
        List<PowerGrid.Target> t = targets();
        if (!simulate) return PowerGrid.push(level, t, amount);
        long room = 0;
        for (PowerGrid.Target x : t) {
            IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, x.pos(), x.side());
            if (e != null && e.canReceive()) room += e.receiveEnergy(amount, true);
            if (room >= amount) break;
        }
        return (int) Math.min(amount, room);
    }

    @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
    @Override public int getEnergyStored() { return 0; }
    @Override public int getMaxEnergyStored() { return Config.BATTERY_TRANSFER.get(); }
    @Override public boolean canExtract() { return false; }
    @Override public boolean canReceive() { return Config.CABLE_ACCEPTS_FOREIGN.get(); }
}
