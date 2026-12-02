package com.gitgaming.datacenter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Opens the Datacenter Manual in the vanilla book screen: pages {@code guide.datacenter.page.1}, 2... until one is missing. */
public final class ManualScreen {
    private ManualScreen() {
    }

    public static void open() {
        List<Component> pages = new ArrayList<>();
        for (int i = 1; I18n.exists("guide.datacenter.page." + i); i++) {
            pages.add(Component.translatable("guide.datacenter.page." + i));
        }
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }
}
