package com.gitgaming.datacenter.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** A machine next to a Machine Interface; {@code side} is the machine's face that touches the interface. */
public record MachineSite(BlockPos pos, Direction side) {}
