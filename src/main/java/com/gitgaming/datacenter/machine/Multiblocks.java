package com.gitgaming.datacenter.machine;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.registry.ModBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/** Structures of the three multiblock machines. See docs/wiki/Multiblocos.md for the blueprints. */
public final class Multiblocks {
    private static final Map<MachineType, Multiblock> CACHE = new EnumMap<>(MachineType.class);

    private Multiblocks() {}

    @Nullable
    public static synchronized Multiblock of(MachineType type) {
        if (!type.multiblock) return null;
        return CACHE.computeIfAbsent(type, Multiblocks::build);
    }

    private static Multiblock.Key block(Supplier<? extends Block> block) {
        return new Multiblock.Key(Component.translatable(block.get().getDescriptionId()), s -> s.is(block.get()));
    }

    private static Multiblock build(MachineType type) {
        Multiblock.Key heat = block(ModBlocks.HEATPROOF_CASING);
        Multiblock.Key air = new Multiblock.Key(Component.translatable("gui.datacenter.multiblock.air"), BlockState::isAir);
        return switch (type) {
            // 3x3x3 furnace shell with three graphite electrodes coming through the roof
            case ARC_FURNACE -> new Multiblock(new String[][]{
                    {"HHH", "HHH", "HHH"},
                    {"HCH", "H.H", "HHH"},
                    {"HHH", "EEE", "HHH"}})
                    .key('H', heat).key('.', air).key('E', block(ModBlocks.GRAPHITE_ELECTRODE));
            // Czochralski puller: quartz crucible ringed by heating coils, a growth chamber above it
            case CRYSTAL_PULLER -> new Multiblock(new String[][]{
                    {"HHH", "HHH", "HHH"},
                    {"KCK", "KQK", "KKK"},
                    {"HGH", "G.G", "HGH"},
                    {"HHH", "HHH", "HHH"}})
                    .key('H', heat).key('K', block(ModBlocks.HEATING_COIL)).key('Q', block(ModBlocks.QUARTZ_CRUCIBLE))
                    .key('G', block(ModBlocks.CLEANROOM_GLASS)).key('.', air);
            // 5x4x5 cleanroom: HEPA ceiling, walls of panels, glass or doors, and the stepper's lens column inside
            case LITHOGRAPHY -> new Multiblock(new String[][]{
                    {"RRRRR", "RRRRR", "RRRRR", "RRRRR", "RRRRR"},
                    {"WWCWW", "W   W", "W L W", "W   W", "WWWWW"},
                    {"WWWWW", "W   W", "W   W", "W   W", "WWWWW"},
                    {"RRRRR", "RFFFR", "RFFFR", "RFFFR", "RRRRR"}})
                    .key('R', block(ModBlocks.CLEANROOM_CASING))
                    .key('W', new Multiblock.Key(Component.translatable("gui.datacenter.multiblock.wall"),
                            s -> s.is(ModBlocks.CLEANROOM_CASING.get()) || s.is(ModBlocks.CLEANROOM_GLASS.get())
                                    || s.is(BlockTags.DOORS)))
                    .key('F', block(ModBlocks.HEPA_FILTER))
                    .key('L', new Multiblock.Key(Component.translatable("gui.datacenter.multiblock.lens"),
                            s -> s.is(ModBlocks.DUV_LENS.get()) || s.is(ModBlocks.EUV_LENS.get()),
                            s -> s.is(ModBlocks.EUV_LENS.get()) ? Config.EUV_QUALITY.get() : Config.DUV_QUALITY.get()));
            default -> throw new IllegalArgumentException(type.id());
        };
    }
}
