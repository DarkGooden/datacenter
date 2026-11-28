package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.item.ChipItem;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Raw materials and intermediates of the GregTech-style production chains: ores, ingots, dusts, plates and wires
 * (all tagged with the common {@code c:} tags, so other mods' tin or silver work too), alloys, and the silicon /
 * wafer / chip chain. Keep the lists in sync with {@code tools/generate_assets.py}.
 */
public final class ModMaterials {
    public static final List<String> ORE_METALS = List.of("tin", "silver", "bauxite");
    public static final List<String> INGOTS = List.of("tin", "silver", "aluminum", "bronze", "steel", "electrum", "solder");
    public static final List<String> DUSTS = List.of("tin", "silver", "aluminum", "copper", "iron", "gold", "bronze",
            "electrum", "bauxite", "coal", "quartz", "sulfur", "obsidian");
    public static final List<String> PLATES = List.of("tin", "silver", "aluminum", "copper", "iron", "gold", "bronze",
            "steel", "electrum");
    public static final List<String> WIRES = List.of("copper", "gold", "silver", "aluminum");
    public static final List<String> STORAGE_BLOCKS = List.of("tin", "silver", "aluminum", "bronze", "steel", "electrum");
    /** Chip families made by lithography. */
    public static final List<String> CHIPS = List.of("cpu", "gpu", "dram", "nand");
    public static final List<String> INTERMEDIATES = List.of(
            "metallurgical_silicon", "polysilicon", "silicon_boule", "silicon_wafer", "silicon_scrap",
            "sulfuric_acid", "photoresist", "fiberglass_sheet", "copper_clad_board", "blank_photomask",
            "heatsink", "fan_module", "psu_module", "hdd_platter", "hdd_motor", "dielectric_coolant");

    public static final Map<String, DeferredItem<? extends Item>> ITEMS = new LinkedHashMap<>();
    public static final Map<String, DeferredBlock<Block>> BLOCKS = new LinkedHashMap<>();

    static {
        for (String m : ORE_METALS) {
            ore(m + "_ore", false);
            ore("deepslate_" + m + "_ore", true);
            item("raw_" + m);
        }
        for (String m : INGOTS) item(m + "_ingot");
        for (String m : DUSTS) item(m + "_dust");
        for (String m : PLATES) item(m + "_plate");
        for (String m : WIRES) item(m + "_wire");
        for (String m : STORAGE_BLOCKS) {
            block(m + "_block", BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5f, 6f)
                    .sound(SoundType.METAL).requiresCorrectToolForDrops());
        }
        for (String m : INTERMEDIATES) item(m);
        for (String c : CHIPS) {
            ITEMS.put("photomask_" + c, ModItems.ITEMS.register("photomask_" + c,
                    () -> new Item(new Item.Properties().stacksTo(1).durability(64).rarity(Rarity.UNCOMMON))));
            chip("exposed_wafer_" + c);
            chip("etched_wafer_" + c);
            chip(c + "_die");
        }
        chip("cpu_package");
        chip("gpu_package");
        chip("dram_chip");
        chip("dram_chip_ecc");
        chip("nand_chip");
        chip("controller_chip");
        chip("gpu_core_basic");
        chip("gpu_core_pro");
    }

    private static void item(String name) {
        ITEMS.put(name, ModItems.ITEMS.register(name, () -> new Item(new Item.Properties())));
    }

    /** Wafers, dies and packages carry the lithography quality used by the chip tester. */
    private static void chip(String name) {
        ITEMS.put(name, ModItems.ITEMS.register(name, () -> new ChipItem(new Item.Properties())));
    }

    private static void ore(String name, boolean deepslate) {
        DeferredBlock<Block> b = ModBlocks.BLOCKS.register(name, () -> new DropExperienceBlock(UniformInt.of(0, 1),
                BlockBehaviour.Properties.of().mapColor(deepslate ? MapColor.DEEPSLATE : MapColor.STONE)
                        .strength(deepslate ? 4.5f : 3f, 3f).sound(deepslate ? SoundType.DEEPSLATE : SoundType.STONE)
                        .requiresCorrectToolForDrops()));
        BLOCKS.put(name, b);
        ITEMS.put(name, ModItems.ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties())));
    }

    static DeferredBlock<Block> block(String name, BlockBehaviour.Properties props) {
        DeferredBlock<Block> b = ModBlocks.BLOCKS.register(name, () -> new Block(props));
        BLOCKS.put(name, b);
        ITEMS.put(name, ModItems.ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties())));
        return b;
    }

    public static Item get(String name) {
        return ITEMS.get(name).get();
    }

    /** Forces class loading so everything is registered before the registries fire. */
    public static void init() {}

    private ModMaterials() {}
}
