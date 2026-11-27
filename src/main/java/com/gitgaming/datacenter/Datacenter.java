package com.gitgaming.datacenter;

import com.gitgaming.datacenter.network.ModPayloads;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.registry.ModCreativeTabs;
import com.gitgaming.datacenter.registry.ModItems;
import com.gitgaming.datacenter.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(Datacenter.MODID)
public class Datacenter {
    public static final String MODID = "datacenter";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Datacenter(IEventBus modBus, ModContainer container) {
        ModComponents.REGISTER.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(ModPayloads::register);
        modBus.addListener(Datacenter::registerCapabilities);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(DatacenterCommands::register);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CONTROLLER.get(),
                (be, side) -> be.getEnergyStorage());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
