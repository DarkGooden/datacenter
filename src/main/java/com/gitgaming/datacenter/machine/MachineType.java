package com.gitgaming.datacenter.machine;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Every processing machine of the mod. Single-block machines are bootstrapped from a crafting table; the three
 * multiblocks (arc furnace, crystal puller, lithography cleanroom) only run once their structure is complete.
 */
public enum MachineType implements StringRepresentable {
    CRUSHER(1, 3, false, false),
    ALLOY_FURNACE(3, 1, false, false),
    METAL_PRESS(1, 1, false, false),
    WIREMILL(1, 1, false, false),
    ASSEMBLER(6, 1, false, false),
    CHEMICAL_REACTOR(3, 2, false, false),
    WAFER_SAW(1, 2, false, false),
    CHIP_TESTER(1, 1, false, false),
    ARC_FURNACE(3, 2, false, true),
    CRYSTAL_PULLER(2, 1, false, true),
    LITHOGRAPHY(2, 1, true, true);

    public static final Codec<MachineType> CODEC = StringRepresentable.fromEnum(MachineType::values);

    public final int inputs;
    public final int outputs;
    public final boolean tool;
    public final boolean multiblock;

    MachineType(int inputs, int outputs, boolean tool, boolean multiblock) {
        this.inputs = inputs;
        this.outputs = outputs;
        this.tool = tool;
        this.multiblock = multiblock;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Registry name of the machine block (multiblock controllers end in _controller). */
    public String blockId() {
        return multiblock ? id() + "_controller" : id();
    }

    @Override
    public String getSerializedName() {
        return id();
    }

    public int toolSlot() {
        return tool ? inputs : -1;
    }

    public int firstOutput() {
        return inputs + (tool ? 1 : 0);
    }

    public int slots() {
        return firstOutput() + outputs;
    }

    @Nullable
    public Multiblock structure() {
        return Multiblocks.of(this);
    }
}
