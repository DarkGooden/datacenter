package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.item.CpuItem;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.item.GpuItem;
import com.gitgaming.datacenter.item.RamItem;
import com.gitgaming.datacenter.item.ServerItem;
import com.gitgaming.datacenter.storage.CpuTier;
import com.gitgaming.datacenter.storage.DriveTier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.gitgaming.datacenter.machine.MachineType;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Datacenter.MODID);

    public static final DeferredItem<BlockItem> SERVER_RACK = block(ModBlocks.SERVER_RACK);
    public static final DeferredItem<BlockItem> CONTROLLER = block(ModBlocks.CONTROLLER);
    public static final DeferredItem<BlockItem> TERMINAL = block(ModBlocks.TERMINAL);
    public static final DeferredItem<BlockItem> CLOUD_GATEWAY = block(ModBlocks.CLOUD_GATEWAY);
    public static final DeferredItem<BlockItem> CLOUD_TERMINAL = block(ModBlocks.CLOUD_TERMINAL);
    public static final DeferredItem<com.gitgaming.datacenter.cloud.CloudLinkCardItem> CLOUD_LINK_CARD = ITEMS.register("cloud_link_card",
            () -> new com.gitgaming.datacenter.cloud.CloudLinkCardItem(new Item.Properties()));
    /** Hidden: how the network shows a stored fluid. Not in the creative tab. */
    public static final DeferredItem<com.gitgaming.datacenter.item.FluidDropItem> FLUID_DROP = ITEMS.register("fluid_drop",
            () -> new com.gitgaming.datacenter.item.FluidDropItem(new Item.Properties()));
    public static final DeferredItem<com.gitgaming.datacenter.item.ManualItem> MANUAL = ITEMS.register("manual",
            () -> new com.gitgaming.datacenter.item.ManualItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.gitgaming.datacenter.cloud.WirelessTerminalItem> WIRELESS_TERMINAL = ITEMS.register("wireless_terminal",
            () -> new com.gitgaming.datacenter.cloud.WirelessTerminalItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> FIBER_CABLE = block(ModBlocks.FIBER_CABLE);
    public static final DeferredItem<BlockItem> COOLING_FAN = block(ModBlocks.COOLING_FAN);
    public static final DeferredItem<BlockItem> CREATIVE_POWER = ITEMS.register("creative_power",
            () -> new BlockItem(ModBlocks.CREATIVE_POWER.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> CIRCUIT_BOARD = ITEMS.register("circuit_board",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<DriveItem> HDD_DRIVE = ITEMS.register("hdd_drive",
            () -> new DriveItem(DriveTier.HDD, new Item.Properties()));
    public static final DeferredItem<DriveItem> SSD_DRIVE = ITEMS.register("ssd_drive",
            () -> new DriveItem(DriveTier.SSD, new Item.Properties()));
    public static final DeferredItem<DriveItem> NVME_DRIVE = ITEMS.register("nvme_drive",
            () -> new DriveItem(DriveTier.NVME, new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<BlockItem> NOC_DISPLAY = block(ModBlocks.NOC_DISPLAY);
    public static final DeferredItem<BlockItem> IMPORT_BUS = block(ModBlocks.IMPORT_BUS);
    public static final DeferredItem<BlockItem> EXPORT_BUS = block(ModBlocks.EXPORT_BUS);
    public static final DeferredItem<BlockItem> MACHINE_INTERFACE = block(ModBlocks.MACHINE_INTERFACE);
    public static final DeferredItem<BlockItem> ACCESS_PORT = block(ModBlocks.ACCESS_PORT);
    public static final DeferredItem<BlockItem> LEVEL_EMITTER = block(ModBlocks.LEVEL_EMITTER);
    public static final DeferredItem<BlockItem> STOCK_KEEPER = block(ModBlocks.STOCK_KEEPER);
    public static final DeferredItem<BlockItem> STORAGE_ARRAY = block(ModBlocks.STORAGE_ARRAY);
    public static final DeferredItem<BlockItem> CONTAINMENT_PANEL = block(ModBlocks.CONTAINMENT_PANEL);
    public static final DeferredItem<BlockItem> BILLING_CONSOLE = block(ModBlocks.BILLING_CONSOLE);
    public static final DeferredItem<BlockItem> SUPPLIER = block(ModBlocks.SUPPLIER);
    public static final DeferredItem<BlockItem> EXASCALE_MAINFRAME = block(ModBlocks.EXASCALE_MAINFRAME);
    public static final DeferredItem<BlockItem> UPTIME_AWARD = block(ModBlocks.UPTIME_AWARD);
    public static final DeferredItem<BlockItem> PATTERN_PROVIDER = block(ModBlocks.PATTERN_PROVIDER);
    public static final DeferredItem<BlockItem> CRYPTO_CONSOLE = !com.gitgaming.datacenter.Features.CRYPTO ? null : block(ModBlocks.CRYPTO_CONSOLE);
    public static final DeferredItem<Item> DATACOIN = !com.gitgaming.datacenter.Features.CRYPTO ? null : ITEMS.register("datacoin", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<com.gitgaming.datacenter.crypto.WalletItem> WALLET = !com.gitgaming.datacenter.Features.CRYPTO ? null : ITEMS.register("wallet",
            () -> new com.gitgaming.datacenter.crypto.WalletItem(new Item.Properties()));
    public static final DeferredItem<com.gitgaming.datacenter.item.PatternItem> PROCESSING_PATTERN = ITEMS.register("processing_pattern",
            () -> new com.gitgaming.datacenter.item.PatternItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.gitgaming.datacenter.billing.ContractItem> CONTRACT_BASIC = ITEMS.register("contract_basic",
            () -> new com.gitgaming.datacenter.billing.ContractItem(com.gitgaming.datacenter.billing.ContractTier.BASIC, new Item.Properties()));
    public static final DeferredItem<com.gitgaming.datacenter.billing.ContractItem> CONTRACT_BUSINESS = ITEMS.register("contract_business",
            () -> new com.gitgaming.datacenter.billing.ContractItem(com.gitgaming.datacenter.billing.ContractTier.BUSINESS, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<com.gitgaming.datacenter.billing.ContractItem> CONTRACT_ENTERPRISE = ITEMS.register("contract_enterprise",
            () -> new com.gitgaming.datacenter.billing.ContractItem(com.gitgaming.datacenter.billing.ContractTier.ENTERPRISE, new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<com.gitgaming.datacenter.billing.ContractItem> CONTRACT_STORAGE = ITEMS.register("contract_storage",
            () -> new com.gitgaming.datacenter.billing.ContractItem(com.gitgaming.datacenter.billing.ContractTier.STORAGE, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<com.gitgaming.datacenter.billing.ContractItem> CONTRACT_BURST = ITEMS.register("contract_burst",
            () -> new com.gitgaming.datacenter.billing.ContractItem(com.gitgaming.datacenter.billing.ContractTier.BURST, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<BlockItem> TAPE_LIBRARY = block(ModBlocks.TAPE_LIBRARY);
    public static final DeferredItem<DriveItem> LTO_TAPE = ITEMS.register("lto_tape",
            () -> new DriveItem(DriveTier.TAPE, new Item.Properties()));

    public static final DeferredItem<ServerItem> SERVER_1U = ITEMS.register("server_1u",
            () -> new ServerItem(com.gitgaming.datacenter.storage.Chassis.U1, new Item.Properties()));
    public static final DeferredItem<ServerItem> SERVER = ITEMS.register("server_2u",
            () -> new ServerItem(com.gitgaming.datacenter.storage.Chassis.U2, new Item.Properties()));
    public static final DeferredItem<ServerItem> SERVER_4U = ITEMS.register("server_4u",
            () -> new ServerItem(com.gitgaming.datacenter.storage.Chassis.U4, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<com.gitgaming.datacenter.item.MotherboardItem> MOTHERBOARD_SINGLE = ITEMS.register("motherboard_single",
            () -> new com.gitgaming.datacenter.item.MotherboardItem(1, 4, new Item.Properties()));
    public static final DeferredItem<com.gitgaming.datacenter.item.MotherboardItem> MOTHERBOARD_DUAL = ITEMS.register("motherboard_dual",
            () -> new com.gitgaming.datacenter.item.MotherboardItem(2, 8, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<com.gitgaming.datacenter.item.OsMediaItem> OS_COMPUTE = ITEMS.register("os_compute",
            () -> new com.gitgaming.datacenter.item.OsMediaItem(com.gitgaming.datacenter.storage.OsRole.COMPUTE, new Item.Properties()));
    public static final DeferredItem<com.gitgaming.datacenter.item.OsMediaItem> OS_STORAGE = ITEMS.register("os_storage",
            () -> new com.gitgaming.datacenter.item.OsMediaItem(com.gitgaming.datacenter.storage.OsRole.STORAGE, new Item.Properties()));
    public static final DeferredItem<com.gitgaming.datacenter.item.OsMediaItem> OS_HYPERVISOR = ITEMS.register("os_hypervisor",
            () -> new com.gitgaming.datacenter.item.OsMediaItem(com.gitgaming.datacenter.storage.OsRole.HYPERVISOR,
                    new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<CpuItem> CPU_BASIC = ITEMS.register("cpu_basic",
            () -> new CpuItem(CpuTier.BASIC, new Item.Properties()));
    public static final DeferredItem<CpuItem> CPU_PRO = ITEMS.register("cpu_pro",
            () -> new CpuItem(CpuTier.PRO, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<CpuItem> CPU_EXTREME = ITEMS.register("cpu_extreme",
            () -> new CpuItem(CpuTier.EXTREME, new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<RamItem> RAM_16 = ITEMS.register("ram_16gb",
            () -> new RamItem(16, false, new Item.Properties()));
    public static final DeferredItem<RamItem> RAM_64 = ITEMS.register("ram_64gb",
            () -> new RamItem(64, false, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<RamItem> RAM_16_ECC = ITEMS.register("ram_16gb_ecc",
            () -> new RamItem(16, true, new Item.Properties()));
    public static final DeferredItem<RamItem> RAM_64_ECC = ITEMS.register("ram_64gb_ecc",
            () -> new RamItem(64, true, new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<GpuItem> GPU_BASIC = ITEMS.register("gpu_basic",
            () -> new GpuItem(GpuItem.Tier.BASIC, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<GpuItem> GPU_PRO = ITEMS.register("gpu_pro",
            () -> new GpuItem(GpuItem.Tier.PRO, new Item.Properties().rarity(Rarity.RARE)));

    public static final Map<MachineType, DeferredItem<BlockItem>> MACHINES = new EnumMap<>(MachineType.class);

    static {
        for (MachineType t : MachineType.values()) MACHINES.put(t, block(ModBlocks.MACHINES.get(t)));
    }

    public static final DeferredItem<BlockItem> SAN_CONSOLE = block(ModBlocks.SAN_CONSOLE);
    public static final DeferredItem<BlockItem> GENERATOR = block(ModBlocks.GENERATOR);
    public static final DeferredItem<BlockItem> BATTERY = block(ModBlocks.BATTERY);
    public static final DeferredItem<BlockItem> CHILLER = block(ModBlocks.CHILLER);
    public static final DeferredItem<BlockItem> IMMERSION_TANK = block(ModBlocks.IMMERSION_TANK);
    public static final DeferredItem<BlockItem> COOLING_TOWER = block(ModBlocks.COOLING_TOWER);
    public static final DeferredItem<BlockItem> TOWER_CASING = block(ModBlocks.TOWER_CASING);
    public static final DeferredItem<BlockItem> TOWER_FAN = block(ModBlocks.TOWER_FAN);
    public static final DeferredItem<BlockItem> POWER_CABLE = block(ModBlocks.POWER_CABLE);
    public static final DeferredItem<BlockItem> MACHINE_CASING = block(ModBlocks.MACHINE_CASING);
    public static final DeferredItem<BlockItem> HEATPROOF_CASING = block(ModBlocks.HEATPROOF_CASING);
    public static final DeferredItem<BlockItem> HEATING_COIL = block(ModBlocks.HEATING_COIL);
    public static final DeferredItem<BlockItem> GRAPHITE_ELECTRODE = block(ModBlocks.GRAPHITE_ELECTRODE);
    public static final DeferredItem<BlockItem> QUARTZ_CRUCIBLE = block(ModBlocks.QUARTZ_CRUCIBLE);
    public static final DeferredItem<BlockItem> CLEANROOM_CASING = block(ModBlocks.CLEANROOM_CASING);
    public static final DeferredItem<BlockItem> CLEANROOM_GLASS = block(ModBlocks.CLEANROOM_GLASS);
    public static final DeferredItem<BlockItem> HEPA_FILTER = block(ModBlocks.HEPA_FILTER);
    public static final DeferredItem<BlockItem> DUV_LENS = block(ModBlocks.DUV_LENS);
    public static final DeferredItem<BlockItem> EUV_LENS = ITEMS.register("euv_lens",
            () -> new BlockItem(ModBlocks.EUV_LENS.get(), new Item.Properties().rarity(Rarity.RARE)));

    private static DeferredItem<BlockItem> block(DeferredBlock<?> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private ModItems() {}
}
