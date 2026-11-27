package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.ControllerBlock;
import com.gitgaming.datacenter.block.CoolingFanBlock;
import com.gitgaming.datacenter.block.CreativePowerBlock;
import com.gitgaming.datacenter.block.FiberCableBlock;
import com.gitgaming.datacenter.block.IoBusBlock;
import com.gitgaming.datacenter.block.MachineInterfaceBlock;
import com.gitgaming.datacenter.block.NocDisplayBlock;
import com.gitgaming.datacenter.block.ServerRackBlock;
import com.gitgaming.datacenter.block.StorageArrayBlock;
import com.gitgaming.datacenter.block.TapeLibraryBlock;
import com.gitgaming.datacenter.block.TerminalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Datacenter.MODID);

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .strength(3.5f, 6.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<ServerRackBlock> SERVER_RACK = BLOCKS.register("server_rack",
            () -> new ServerRackBlock(machine().noOcclusion()));

    public static final DeferredBlock<FiberCableBlock> FIBER_CABLE = BLOCKS.register("fiber_cable",
            () -> new FiberCableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.4f)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 4)
                    .noOcclusion()));

    public static final DeferredBlock<ControllerBlock> CONTROLLER = BLOCKS.register("controller",
            () -> new ControllerBlock(machine()
                    .lightLevel(state -> state.getValue(ControllerBlock.ACTIVE) ? 9 : 0)));

    public static final DeferredBlock<TerminalBlock> TERMINAL = BLOCKS.register("terminal",
            () -> new TerminalBlock(machine().lightLevel(state -> 6)));

    public static final DeferredBlock<CoolingFanBlock> COOLING_FAN = BLOCKS.register("cooling_fan",
            () -> new CoolingFanBlock(machine()));

    public static final DeferredBlock<CreativePowerBlock> CREATIVE_POWER = BLOCKS.register("creative_power",
            () -> new CreativePowerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1.0f, 3_600_000.0f)
                    .sound(SoundType.METAL)
                    .noLootTable()));

    public static final DeferredBlock<NocDisplayBlock> NOC_DISPLAY = BLOCKS.register("noc_display",
            () -> new NocDisplayBlock(machine().noOcclusion().lightLevel(state -> 7)));

    public static final DeferredBlock<IoBusBlock> IMPORT_BUS = BLOCKS.register("import_bus",
            () -> new IoBusBlock(machine().noOcclusion().strength(1.5f), false));
    public static final DeferredBlock<IoBusBlock> EXPORT_BUS = BLOCKS.register("export_bus",
            () -> new IoBusBlock(machine().noOcclusion().strength(1.5f), true));
    public static final DeferredBlock<MachineInterfaceBlock> MACHINE_INTERFACE = BLOCKS.register("machine_interface",
            () -> new MachineInterfaceBlock(machine()));

    public static final DeferredBlock<TapeLibraryBlock> TAPE_LIBRARY = BLOCKS.register("tape_library",
            () -> new TapeLibraryBlock(machine()));

    public static final DeferredBlock<StorageArrayBlock> STORAGE_ARRAY = BLOCKS.register("storage_array",
            () -> new StorageArrayBlock(machine()));

    private ModBlocks() {}
}
