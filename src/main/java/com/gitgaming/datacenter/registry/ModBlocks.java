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
import com.gitgaming.datacenter.machine.MachineBlock;
import com.gitgaming.datacenter.machine.MachineType;
import com.gitgaming.datacenter.power.BatteryBlock;
import com.gitgaming.datacenter.power.GeneratorBlock;
import com.gitgaming.datacenter.power.PowerCableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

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
    public static final DeferredBlock<com.gitgaming.datacenter.cloud.CloudTerminalBlock> CLOUD_TERMINAL = BLOCKS.register("cloud_terminal",
            () -> new com.gitgaming.datacenter.cloud.CloudTerminalBlock(machine().lightLevel(state -> 6)));
    public static final DeferredBlock<com.gitgaming.datacenter.cloud.CloudGatewayBlock> CLOUD_GATEWAY = BLOCKS.register("cloud_gateway",
            () -> new com.gitgaming.datacenter.cloud.CloudGatewayBlock(machine().lightLevel(state -> 4)));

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
    public static final DeferredBlock<com.gitgaming.datacenter.block.AccessPortBlock> ACCESS_PORT = BLOCKS.register("access_port",
            () -> new com.gitgaming.datacenter.block.AccessPortBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.block.FilterDeviceBlock> LEVEL_EMITTER = BLOCKS.register("level_emitter",
            () -> new com.gitgaming.datacenter.block.FilterDeviceBlock(machine(), true));
    public static final DeferredBlock<com.gitgaming.datacenter.block.FilterDeviceBlock> STOCK_KEEPER = BLOCKS.register("stock_keeper",
            () -> new com.gitgaming.datacenter.block.FilterDeviceBlock(machine(), false));

    public static final DeferredBlock<com.gitgaming.datacenter.block.ContainmentPanelBlock> CONTAINMENT_PANEL = BLOCKS.register("containment_panel",
            () -> new com.gitgaming.datacenter.block.ContainmentPanelBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE)
                    .strength(1.0f).sound(SoundType.GLASS).noOcclusion().isValidSpawn((st, l, ps, e) -> false)
                    .isRedstoneConductor((st, l, ps) -> false).isSuffocating((st, l, ps) -> false).isViewBlocking((st, l, ps) -> false)));

    public static final DeferredBlock<com.gitgaming.datacenter.billing.BillingConsoleBlock> BILLING_CONSOLE = BLOCKS.register("billing_console",
            () -> new com.gitgaming.datacenter.billing.BillingConsoleBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.company.SupplierBlock> SUPPLIER = BLOCKS.register("hardware_supplier",
            () -> new com.gitgaming.datacenter.company.SupplierBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.block.ExascaleMainframeBlock> EXASCALE_MAINFRAME = BLOCKS.register("exascale_mainframe",
            () -> new com.gitgaming.datacenter.block.ExascaleMainframeBlock(machine().lightLevel(s -> s.getValue(com.gitgaming.datacenter.block.ExascaleMainframeBlock.ONLINE) ? 7 : 0)));
    public static final DeferredBlock<com.gitgaming.datacenter.block.UptimeAwardBlock> UPTIME_AWARD = BLOCKS.register("uptime_award",
            () -> new com.gitgaming.datacenter.block.UptimeAwardBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(1.5f, 6.0f).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<com.gitgaming.datacenter.block.PatternProviderBlock> PATTERN_PROVIDER = BLOCKS.register("pattern_provider",
            () -> new com.gitgaming.datacenter.block.PatternProviderBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.crypto.CryptoConsoleBlock> CRYPTO_CONSOLE = !com.gitgaming.datacenter.Features.CRYPTO ? null
            : BLOCKS.register("crypto_console", () -> new com.gitgaming.datacenter.crypto.CryptoConsoleBlock(machine()));

    public static final DeferredBlock<TapeLibraryBlock> TAPE_LIBRARY = BLOCKS.register("tape_library",
            () -> new TapeLibraryBlock(machine()));

    public static final DeferredBlock<StorageArrayBlock> STORAGE_ARRAY = BLOCKS.register("storage_array",
            () -> new StorageArrayBlock(machine()));

    // ---------------------------------------------------------------- production

    public static final Map<MachineType, DeferredBlock<MachineBlock>> MACHINES = new EnumMap<>(MachineType.class);

    static {
        for (MachineType t : MachineType.values()) {
            MACHINES.put(t, BLOCKS.register(t.blockId(), () -> new MachineBlock(machine()
                    .lightLevel(s -> s.getValue(MachineBlock.ACTIVE) ? 8 : 0), t)));
        }
    }

    public static final DeferredBlock<GeneratorBlock> GENERATOR = BLOCKS.register("combustion_generator",
            () -> new GeneratorBlock(machine().lightLevel(s -> s.getValue(MachineBlock.ACTIVE) ? 10 : 0)));
    public static final DeferredBlock<BatteryBlock> BATTERY = BLOCKS.register("battery_bank",
            () -> new BatteryBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.power.ChillerBlock> CHILLER = BLOCKS.register("chiller",
            () -> new com.gitgaming.datacenter.power.ChillerBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.power.ImmersionTankBlock> IMMERSION_TANK = BLOCKS.register("immersion_tank",
            () -> new com.gitgaming.datacenter.power.ImmersionTankBlock(machine()));
    public static final DeferredBlock<com.gitgaming.datacenter.power.CoolingTowerBlock> COOLING_TOWER = BLOCKS.register("cooling_tower_controller",
            () -> new com.gitgaming.datacenter.power.CoolingTowerBlock(machine()));
    public static final DeferredBlock<Block> TOWER_CASING = BLOCKS.register("tower_casing",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3f, 8f).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> TOWER_FAN = BLOCKS.register("tower_fan",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3f, 6f).sound(SoundType.METAL)
                    .requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredBlock<PowerCableBlock> POWER_CABLE = BLOCKS.register("power_cable",
            () -> new PowerCableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.4f)
                    .sound(SoundType.WOOL).noOcclusion()));

    private static BlockBehaviour.Properties casing() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<Block> MACHINE_CASING = BLOCKS.register("machine_casing", () -> new Block(casing()));
    public static final DeferredBlock<Block> HEATPROOF_CASING = BLOCKS.register("heatproof_casing", () -> new Block(casing()));
    public static final DeferredBlock<Block> HEATING_COIL = BLOCKS.register("heating_coil",
            () -> new Block(casing().lightLevel(s -> 6)));
    public static final DeferredBlock<Block> GRAPHITE_ELECTRODE = BLOCKS.register("graphite_electrode",
            () -> new Block(casing().mapColor(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<Block> QUARTZ_CRUCIBLE = BLOCKS.register("quartz_crucible",
            () -> new Block(casing().mapColor(MapColor.QUARTZ).sound(SoundType.GLASS).noOcclusion()));
    public static final DeferredBlock<Block> CLEANROOM_CASING = BLOCKS.register("cleanroom_casing",
            () -> new Block(casing().mapColor(MapColor.SNOW)));
    public static final DeferredBlock<TransparentBlock> CLEANROOM_GLASS = BLOCKS.register("cleanroom_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(1.5f)
                    .sound(SoundType.GLASS).noOcclusion().isViewBlocking((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false)));
    public static final DeferredBlock<Block> HEPA_FILTER = BLOCKS.register("hepa_filter",
            () -> new Block(casing().mapColor(MapColor.SNOW).lightLevel(s -> 12)));
    public static final DeferredBlock<Block> DUV_LENS = BLOCKS.register("duv_lens",
            () -> new Block(casing().noOcclusion().lightLevel(s -> 7)));
    public static final DeferredBlock<Block> EUV_LENS = BLOCKS.register("euv_lens",
            () -> new Block(casing().noOcclusion().lightLevel(s -> 10)));

    public static final DeferredBlock<com.gitgaming.datacenter.san.SanConsoleBlock> SAN_CONSOLE = BLOCKS.register("san_console",
            () -> new com.gitgaming.datacenter.san.SanConsoleBlock(machine().lightLevel(s -> 5)));

    private ModBlocks() {}
}
