package com.gitgaming.datacenter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Opens the Datacenter Manual: the full guide (assets/datacenter/guides, with 3D scenes) in GuideME when it is installed,
 * else the vanilla book screen with the pages {@code guide.datacenter.page.1}, 2... until one is missing.
 */
public final class ManualScreen {
    private ManualScreen() {
    }

    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        if (net.neoforged.fml.ModList.get().isLoaded("guideme") && mc.player != null) {
            // GuideME's client command: no compile-time dependency on it
            mc.player.connection.sendCommand("guidemec datacenter:guide open");
            return;
        }
        List<Component> pages = new ArrayList<>();
        for (int i = 1; I18n.exists("guide.datacenter.page." + i); i++) {
            pages.add(Component.translatable("guide.datacenter.page." + i));
        }
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }
}
