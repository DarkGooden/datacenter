package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Finds the FE consumers reachable from a source through copper power cables (and directly adjacent ones) and
 * splits the source's output between them. Generators are never targets; batteries are skipped when the source
 * is itself a battery, so banks do not ping-pong energy.
 */
public final class PowerGrid {
    /** Something receiving energy: a block position and the face we push into. */
    public record Target(BlockPos pos, Direction side) {}

    private PowerGrid() {}

    public static List<Target> scan(Level level, BlockPos source, boolean fromBattery) {
        List<Target> out = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(source);
        queue.add(source);
        int budget = Config.CABLE_RANGE.get();
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (!seen.add(n)) continue;
                var state = level.getBlockState(n);
                if (state.getBlock() instanceof PowerCableBlock) {
                    if (--budget > 0) queue.add(n);
                    continue;
                }
                if (state.getBlock() instanceof GeneratorBlock) continue;
                if (fromBattery && state.getBlock() instanceof BatteryBlock) continue;
                IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, n, d.getOpposite());
                if (e != null && e.canReceive()) out.add(new Target(n, d.getOpposite()));
            }
        }
        return out;
    }

    /**
     * Pushes up to {@code amount} FE into the targets, sharing it evenly (what one target refuses goes to the
     * others). The other consumers first get what brings them to {@code gridReserve} of their capacity, then the
     * batteries charge, then the consumers fill up with what is left (a controller's big buffer no longer keeps
     * the banks empty).
     *
     * @return FE actually delivered
     */
    public static int push(Level level, List<Target> targets, int amount) {
        if (amount <= 0 || targets.isEmpty()) return 0;
        List<IEnergyStorage> consumers = new ArrayList<>(), banks = new ArrayList<>();
        for (Target t : targets) {
            IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, t.pos(), t.side());
            if (e == null || !e.canReceive()) continue;
            if (level.getBlockState(t.pos()).getBlock() instanceof BatteryBlock) banks.add(e);
            else consumers.add(e);
        }
        List<IEnergyStorage> it = critical(level, targets, consumers);
        int left = amount - topUp(it, amount);
        left -= topUp(consumers, left);
        left -= share(banks, left);
        left -= share(it, left);
        left -= share(consumers, left);
        return amount - left;
    }

    /**
     * A battery's discharge: pushes up to {@code amount} FE into the consumers, but only what brings each to
     * {@code gridReserve} of its capacity, so the bank holds the grid's charge instead of emptying itself into the
     * controller's buffer.
     *
     * @return FE actually delivered
     */
    /** True while a battery bank discharges (so a controller in a generator trip still takes it). */
    public static boolean DISCHARGING;

    public static int pushReserve(Level level, List<Target> targets, int amount) {
        if (amount <= 0 || targets.isEmpty()) return 0;
        DISCHARGING = true;
        try {
            return pushReserveInner(level, targets, amount);
        } finally {
            DISCHARGING = false;
        }
    }

    private static int pushReserveInner(Level level, List<Target> targets, int amount) {
        List<IEnergyStorage> consumers = new ArrayList<>();
        for (Target t : targets) {
            IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, t.pos(), t.side());
            if (e != null && e.canReceive() && !(level.getBlockState(t.pos()).getBlock() instanceof BatteryBlock)) consumers.add(e);
        }
        List<IEnergyStorage> it = critical(level, targets, consumers);
        int given = topUp(it, amount);
        return given + topUp(consumers, amount - given);
    }

    /**
     * With {@code gridItPriority}, moves the datacenter's own load (controller, chiller, cooling, anything that is
     * not a production machine) out of {@code consumers} into the list returned, which is served first; without it
     * returns an empty list and leaves {@code consumers} alone.
     */
    private static List<IEnergyStorage> critical(Level level, List<Target> targets, List<IEnergyStorage> consumers) {
        List<IEnergyStorage> it = new ArrayList<>();
        if (!Config.GRID_IT_PRIORITY.get()) return it;
        for (Target t : targets) {
            if (level.getBlockEntity(t.pos()) instanceof com.gitgaming.datacenter.machine.MachineBlockEntity) continue;
            if (level.getBlockState(t.pos()).getBlock() instanceof BatteryBlock) continue;
            IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, t.pos(), t.side());
            if (e != null && consumers.remove(e)) it.add(e);
        }
        return it;
    }

    /** Brings each consumer up to {@code gridReserve} of its capacity, sharing {@code amount} evenly among those below. */
    private static int topUp(List<IEnergyStorage> consumers, int amount) {
        double reserve = Config.GRID_RESERVE.get();
        int given = 0;
        List<IEnergyStorage> open = new ArrayList<>();
        for (IEnergyStorage e : consumers) if (need(e, reserve) > 0) open.add(e);
        while (amount - given > 0 && !open.isEmpty()) {
            int each = Math.max(1, (amount - given) / open.size());
            List<IEnergyStorage> next = new ArrayList<>();
            for (IEnergyStorage e : open) {
                int want = Math.min(Math.min(each, need(e, reserve)), amount - given);
                if (want <= 0) continue;
                int r = e.receiveEnergy(want, false);
                given += r;
                if (r >= want && need(e, reserve) > 0) next.add(e);
            }
            if (next.size() == open.size() && each == 1) break;
            open = next;
        }
        return given;
    }

    private static int need(IEnergyStorage e, double reserve) {
        return (int) Math.ceil(e.getMaxEnergyStored() * reserve) - e.getEnergyStored();
    }

    private static int share(List<IEnergyStorage> list, int amount) {
        int given = 0;
        List<IEnergyStorage> open = new ArrayList<>(list);
        while (amount - given > 0 && !open.isEmpty()) {
            int each = Math.max(1, (amount - given) / open.size());
            List<IEnergyStorage> next = new ArrayList<>();
            for (IEnergyStorage e : open) {
                int want = Math.min(each, amount - given);
                if (want <= 0) break;
                int r = e.receiveEnergy(want, false);
                given += r;
                if (r >= want) next.add(e);
            }
            if (next.size() == open.size() && each == 1 && given >= amount) break;
            open = next;
        }
        return given;
    }
}
