package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.CreativePowerBlockEntity;
import com.gitgaming.datacenter.block.entity.IoBusBlockEntity;
import com.gitgaming.datacenter.block.entity.NocDisplayBlockEntity;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.block.entity.TapeLibraryBlockEntity;
import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Datacenter.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServerRackBlockEntity>> SERVER_RACK =
            BLOCK_ENTITIES.register("server_rack", () -> BlockEntityType.Builder
                    .of(ServerRackBlockEntity::new, ModBlocks.SERVER_RACK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ControllerBlockEntity>> CONTROLLER =
            BLOCK_ENTITIES.register("controller", () -> BlockEntityType.Builder
                    .of(ControllerBlockEntity::new, ModBlocks.CONTROLLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerminalBlockEntity>> TERMINAL =
            BLOCK_ENTITIES.register("terminal", () -> BlockEntityType.Builder
                    .of(TerminalBlockEntity::new, ModBlocks.TERMINAL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.cloud.CloudGatewayBlockEntity>> CLOUD_GATEWAY =
            BLOCK_ENTITIES.register("cloud_gateway", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.cloud.CloudGatewayBlockEntity::new, ModBlocks.CLOUD_GATEWAY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.cloud.CloudTerminalBlockEntity>> CLOUD_TERMINAL =
            BLOCK_ENTITIES.register("cloud_terminal", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.cloud.CloudTerminalBlockEntity::new, ModBlocks.CLOUD_TERMINAL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativePowerBlockEntity>> CREATIVE_POWER =
            BLOCK_ENTITIES.register("creative_power", () -> BlockEntityType.Builder
                    .of(CreativePowerBlockEntity::new, ModBlocks.CREATIVE_POWER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NocDisplayBlockEntity>> NOC_DISPLAY =
            BLOCK_ENTITIES.register("noc_display", () -> BlockEntityType.Builder
                    .of(NocDisplayBlockEntity::new, ModBlocks.NOC_DISPLAY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IoBusBlockEntity>> IO_BUS =
            BLOCK_ENTITIES.register("io_bus", () -> BlockEntityType.Builder
                    .of(IoBusBlockEntity::new, ModBlocks.IMPORT_BUS.get(), ModBlocks.EXPORT_BUS.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.block.entity.AccessPortBlockEntity>> ACCESS_PORT =
            BLOCK_ENTITIES.register("access_port", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.block.entity.AccessPortBlockEntity::new, ModBlocks.ACCESS_PORT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.block.entity.LevelEmitterBlockEntity>> LEVEL_EMITTER =
            BLOCK_ENTITIES.register("level_emitter", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.block.entity.LevelEmitterBlockEntity::new, ModBlocks.LEVEL_EMITTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.billing.BillingConsoleBlockEntity>> BILLING_CONSOLE =
            BLOCK_ENTITIES.register("billing_console", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.billing.BillingConsoleBlockEntity::new, ModBlocks.BILLING_CONSOLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.block.entity.ExascaleMainframeBlockEntity>> EXASCALE_MAINFRAME =
            BLOCK_ENTITIES.register("exascale_mainframe", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.block.entity.ExascaleMainframeBlockEntity::new, ModBlocks.EXASCALE_MAINFRAME.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.block.entity.PatternProviderBlockEntity>> PATTERN_PROVIDER =
            BLOCK_ENTITIES.register("pattern_provider", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.block.entity.PatternProviderBlockEntity::new, ModBlocks.PATTERN_PROVIDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.crypto.CryptoConsoleBlockEntity>> CRYPTO_CONSOLE = !com.gitgaming.datacenter.Features.CRYPTO ? null :
            BLOCK_ENTITIES.register("crypto_console", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.crypto.CryptoConsoleBlockEntity::new, ModBlocks.CRYPTO_CONSOLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.block.entity.StockKeeperBlockEntity>> STOCK_KEEPER =
            BLOCK_ENTITIES.register("stock_keeper", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.block.entity.StockKeeperBlockEntity::new, ModBlocks.STOCK_KEEPER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TapeLibraryBlockEntity>> TAPE_LIBRARY =
            BLOCK_ENTITIES.register("tape_library", () -> BlockEntityType.Builder
                    .of(TapeLibraryBlockEntity::new, ModBlocks.TAPE_LIBRARY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageArrayBlockEntity>> STORAGE_ARRAY =
            BLOCK_ENTITIES.register("storage_array", () -> BlockEntityType.Builder
                    .of(StorageArrayBlockEntity::new, ModBlocks.STORAGE_ARRAY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.machine.MachineBlockEntity>> MACHINE =
            BLOCK_ENTITIES.register("machine", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.machine.MachineBlockEntity::new,
                            ModBlocks.MACHINES.values().stream().map(b -> (net.minecraft.world.level.block.Block) b.get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.power.GeneratorBlockEntity>> GENERATOR =
            BLOCK_ENTITIES.register("combustion_generator", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.power.GeneratorBlockEntity::new, ModBlocks.GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.power.BatteryBlockEntity>> BATTERY =
            BLOCK_ENTITIES.register("battery_bank", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.power.BatteryBlockEntity::new, ModBlocks.BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.san.SanConsoleBlockEntity>> SAN_CONSOLE =
            BLOCK_ENTITIES.register("san_console", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.san.SanConsoleBlockEntity::new, ModBlocks.SAN_CONSOLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.power.ChillerBlockEntity>> CHILLER =
            BLOCK_ENTITIES.register("chiller", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.power.ChillerBlockEntity::new, ModBlocks.CHILLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.power.ImmersionTankBlockEntity>> IMMERSION_TANK =
            BLOCK_ENTITIES.register("immersion_tank", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.power.ImmersionTankBlockEntity::new, ModBlocks.IMMERSION_TANK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.gitgaming.datacenter.power.CoolingTowerBlockEntity>> COOLING_TOWER =
            BLOCK_ENTITIES.register("cooling_tower", () -> BlockEntityType.Builder
                    .of(com.gitgaming.datacenter.power.CoolingTowerBlockEntity::new, ModBlocks.COOLING_TOWER.get()).build(null));

    private ModBlockEntities() {}
}
