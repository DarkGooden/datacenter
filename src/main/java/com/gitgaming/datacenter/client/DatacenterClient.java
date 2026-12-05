package com.gitgaming.datacenter.client;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.client.render.NocDisplayRenderer;
import com.gitgaming.datacenter.client.render.RackRenderer;
import com.gitgaming.datacenter.client.screen.IoBusScreen;
import com.gitgaming.datacenter.client.screen.RackScreen;
import com.gitgaming.datacenter.client.screen.ServerScreen;
import com.gitgaming.datacenter.client.screen.TapeLibraryScreen;
import com.gitgaming.datacenter.client.screen.StorageArrayScreen;
import com.gitgaming.datacenter.client.render.StorageArrayRenderer;
import com.gitgaming.datacenter.client.screen.TerminalScreen;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Datacenter.MODID, dist = Dist.CLIENT)
public class DatacenterClient {
    public DatacenterClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(DatacenterClient::registerScreens);
        modBus.addListener(DatacenterClient::registerRenderers);
        modBus.addListener(FluidDropColors::register);
        // In-game config screen (Mods > Datacenter > Config): lets players switch CASUAL / HARDCORE.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        ShowcaseCapture.init();
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TERMINAL.get(), TerminalScreen::new);
        event.register(ModMenus.RACK.get(), RackScreen::new);
        event.register(ModMenus.SERVER.get(), ServerScreen::new);
        event.register(ModMenus.IO_BUS.get(), IoBusScreen::new);
        event.register(ModMenus.TAPE_LIBRARY.get(), TapeLibraryScreen::new);
        event.register(ModMenus.STORAGE_ARRAY.get(), StorageArrayScreen::new);
        event.register(ModMenus.MACHINE.get(), com.gitgaming.datacenter.client.screen.MachineScreen::new);
        event.register(ModMenus.POWER.get(), com.gitgaming.datacenter.client.screen.PowerScreen::new);
        event.register(ModMenus.SAN.get(), com.gitgaming.datacenter.client.screen.SanScreen::new);
        event.register(ModMenus.PATTERN.get(), com.gitgaming.datacenter.client.screen.PatternScreen::new);
        event.register(ModMenus.CRYPTO.get(), com.gitgaming.datacenter.client.screen.CryptoScreen::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SERVER_RACK.get(), RackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.NOC_DISPLAY.get(), NocDisplayRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.STORAGE_ARRAY.get(), StorageArrayRenderer::new);
    }
}
