package com.gitgaming.datacenter.dev;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Consumer;

/**
 * The test bot driven by {@code /dcbot} (see {@link BotCommands}). A survival fake player that, unlike NeoForge's,
 * really opens menus (server side only: there is no client) and keeps the messages blocks send it, so whoever
 * drives it by commands reads what a player would see on screen.
 */
public final class BotPlayer extends FakePlayer {
    private int menuCounter;
    String menuTitle = "";
    final List<String> messages = new ArrayList<>();
    /** Blocks walked by goto, and ticks a player would have spent digging, so a playtest can measure effort. */
    double travelled;
    long workTicks;

    BotPlayer(ServerLevel level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public OptionalInt openMenu(@Nullable MenuProvider provider, @Nullable Consumer<RegistryFriendlyByteBuf> extraData) {
        if (provider == null) return OptionalInt.empty();
        if (containerMenu != inventoryMenu) closeContainer();
        menuCounter = menuCounter % 100 + 1;
        AbstractContainerMenu menu = provider.createMenu(menuCounter, getInventory(), this);
        if (menu == null) return OptionalInt.empty();
        containerMenu = menu;
        menuTitle = provider.getDisplayName().getString();
        return OptionalInt.of(menuCounter);
    }

    @Override
    public void displayClientMessage(Component message, boolean actionBar) {
        note(message);
    }

    @Override
    public void sendSystemMessage(Component message, boolean overlay) {
        note(message);
    }

    private void note(Component message) {
        if (messages.size() < 20) messages.add(message.getString());
    }

    /** Ends the item use now, as holding right-click until it is done would. */
    void finishUsing() {
        if (isUsingItem()) completeUsingItem();
    }

    /** Fills the attack cooldown, as waiting for it before a swing. */
    void chargeAttack() {
        attackStrengthTicker = 100;
    }

    /** The messages received since the last call. */
    List<String> takeMessages() {
        List<String> out = new ArrayList<>(messages);
        messages.clear();
        return out;
    }
}
