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

    /**
     * NeoForge's FakePlayer refuses every vehicle; a player boards boats, minecarts and Ad Astra's rockets, so the bot
     * runs Entity.startRiding's own steps again (a super call would land in FakePlayer's refusal). Reflection, as the
     * fields are private to Entity.
     */
    @Override
    public boolean startRiding(net.minecraft.world.entity.Entity vehicle, boolean force) {
        try {
            Class<net.minecraft.world.entity.Entity> e = net.minecraft.world.entity.Entity.class;
            java.lang.reflect.Method could = e.getDeclaredMethod("couldAcceptPassenger");
            java.lang.reflect.Method canAdd = e.getDeclaredMethod("canAddPassenger", e);
            java.lang.reflect.Method add = e.getDeclaredMethod("addPassenger", e);
            java.lang.reflect.Field field = e.getDeclaredField("vehicle");
            for (java.lang.reflect.AccessibleObject o : new java.lang.reflect.AccessibleObject[]{could, canAdd, add, field}) o.setAccessible(true);
            if (vehicle == getVehicle() || !(boolean) could.invoke(vehicle)) return false;
            for (net.minecraft.world.entity.Entity v = vehicle; v.getVehicle() != null; v = v.getVehicle())
                if (v.getVehicle() == this) return false;
            if (!net.neoforged.neoforge.event.EventHooks.canMountEntity(this, vehicle, true)) return false;
            if (!force && (!canRide(vehicle) || !(boolean) canAdd.invoke(vehicle, this))) return false;
            if (isPassenger()) stopRiding();
            setPose(net.minecraft.world.entity.Pose.STANDING);
            field.set(this, vehicle);
            add.invoke(vehicle, this);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            com.mojang.logging.LogUtils.getLogger().warn("bot could not ride {}", vehicle, ex);
            return false;
        }
    }

    /**
     * Riding, the level ticks the passenger through rideTick, not tick: ServerPlayer's would fire the tick events
     * other mods answer with packets (AppleSkin), and the bot has no connection. So it only follows its vehicle.
     */
    @Override
    public void rideTick() {
        setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        if (getVehicle() != null) getVehicle().positionRider(this);
    }

    /**
     * A vehicle a player steers moves on that player's client (Entity.isControlledByLocalInstance); the bot has none,
     * so it claims to be its own client and the server moves what it rides (the only use of this outside the client).
     */
    @Override
    public boolean isLocalPlayer() {
        return true;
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
