package com.gitgaming.datacenter.menu;

import net.minecraft.core.BlockPos;

/** A block whose menu is the filter menu: import/export modules, the Level Emitter and the Stock Keeper. */
public interface FilterDevice {
    FilterSettings filterSettings();

    BlockPos getBlockPos();
}
