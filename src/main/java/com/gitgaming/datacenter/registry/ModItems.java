package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.storage.DriveTier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Datacenter.MODID);

    public static final DeferredItem<BlockItem> SERVER_RACK = block(ModBlocks.SERVER_RACK);
    public static final DeferredItem<BlockItem> CONTROLLER = block(ModBlocks.CONTROLLER);
    public static final DeferredItem<BlockItem> TERMINAL = block(ModBlocks.TERMINAL);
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

    private static DeferredItem<BlockItem> block(DeferredBlock<?> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private ModItems() {}
}
