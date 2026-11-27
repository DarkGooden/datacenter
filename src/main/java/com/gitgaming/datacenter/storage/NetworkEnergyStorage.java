package com.gitgaming.datacenter.storage;

import net.neoforged.neoforge.energy.EnergyStorage;

/** FE buffer that accepts energy from outside and is drained internally by the network. */
public class NetworkEnergyStorage extends EnergyStorage {
    private final Runnable onChange;

    public NetworkEnergyStorage(int capacity, Runnable onChange) {
        super(capacity, capacity, 0);
        this.onChange = onChange;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        int received = super.receiveEnergy(toReceive, simulate);
        if (received > 0 && !simulate) onChange.run();
        return received;
    }

    public boolean consume(long amount) {
        if (amount <= 0) return true;
        if (energy < amount) return false;
        energy -= (int) amount;
        onChange.run();
        return true;
    }
}
