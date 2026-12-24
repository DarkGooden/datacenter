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
        com.gitgaming.datacenter.registry.ModSounds.SOUNDS.register(modBus);
        com.gitgaming.datacenter.registry.ModMaterials.init();
        com.gitgaming.datacenter.registry.ModRecipes.TYPES.register(modBus);
        com.gitgaming.datacenter.registry.ModRecipes.SERIALIZERS.register(modBus);
        com.gitgaming.datacenter.registry.ModRecipes.CONDITIONS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(ModPayloads::register);
        modBus.addListener(com.gitgaming.datacenter.cloud.CloudChunks::register);
        modBus.addListener(Datacenter::registerCapabilities);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(DatacenterCommands::register);
        NeoForge.EVENT_BUS.addListener(com.gitgaming.datacenter.company.CompanyCommands::register);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                com.gitgaming.datacenter.company.CompanyData.get(e.getServer()).syncAll(e.getServer()));
        com.gitgaming.datacenter.dev.BotCommands.init();
        com.gitgaming.datacenter.security.NetworkSecurity.register();
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // power cables take FE from other mods' generators and share it through the grid
        event.registerBlock(Capabilities.EnergyStorage.BLOCK,
                (level, pos, state, be, side) -> new com.gitgaming.datacenter.power.CableEnergyInput(level, pos, side),
                com.gitgaming.datacenter.registry.ModBlocks.POWER_CABLE.get());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CONTROLLER.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.ACCESS_PORT.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.ACCESS_PORT.get(), (be, side) -> be.fluids());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.MACHINE.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.MACHINE.get(), (be, side) -> be.automation);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.GENERATOR.get(), (be, side) -> be.external());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.GENERATOR.get(), (be, side) -> be.fuel());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.BATTERY.get(), (be, side) -> be.storage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CHILLER.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CHILLER.get(), (be, side) -> be.water());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.IMMERSION_TANK.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.IMMERSION_TANK.get(), (be, side) -> be.bottles());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.COOLING_TOWER.get(), (be, side) -> be.energy());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
