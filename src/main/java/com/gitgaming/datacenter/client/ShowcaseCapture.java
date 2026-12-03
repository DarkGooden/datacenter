package com.gitgaming.datacenter.client;

import com.gitgaming.datacenter.Datacenter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.InteractionHand;
import com.gitgaming.datacenter.client.screen.TerminalScreen;
import com.gitgaming.datacenter.menu.RackMenu;
import com.gitgaming.datacenter.network.OpenServerPayload;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Development-only helper that takes the wiki screenshots automatically.
 * Enabled with {@code -Ddatacenter.showcase=true} (gradle: {@code -Pshowcase}) together with the
 * {@code tools/datapacks/dcshow} datapack, which sends {@code SHOT_*} and {@code GUI_*} chat markers.
 */
public final class ShowcaseCapture {
    private record Task(int dueTick, Runnable action) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private static int tick;

    private ShowcaseCapture() {}

    public static void init() {
        if (!Boolean.getBoolean("datacenter.showcase")) return;
        Datacenter.LOGGER.info("Datacenter showcase capture enabled");
        NeoForge.EVENT_BUS.addListener(ShowcaseCapture::onChat);
        NeoForge.EVENT_BUS.addListener(ShowcaseCapture::onTick);
    }

    private static void onChat(ClientChatReceivedEvent event) {
        String text = event.getMessage().getString();
        Minecraft mc = Minecraft.getInstance();
        for (String word : text.split("\\s+")) {
            if (word.startsWith("SHOT_")) {
                String name = word.toLowerCase(Locale.ROOT);
                mc.options.hideGui = true;
                schedule(50, () -> shoot(name));
            } else if (word.startsWith("HUD_")) {
                // the world with the HUD (and the Jade overlay) on, chat cleared
                String name = word.toLowerCase(Locale.ROOT);
                mc.options.hideGui = false;
                schedule(50, () -> mc.gui.getChat().clearMessages(false));
                schedule(70, () -> shoot(name));
            } else if (word.startsWith("GUI_")) {
                // GUI_NAME[@x,y,z][#arg]: use that block instead of the one under the crosshair; arg "s<n>" opens
                // server n of a rack, arg "craft" switches a terminal to its craft tab, "jobs" to its job list, "item" uses the held item instead of a block
                String[] hash = word.split("#", 2);
                String arg = hash.length > 1 ? hash[1] : "";
                String[] parts = hash[0].split("@");
                String name = parts[0].toLowerCase(Locale.ROOT);
                BlockPos at = null;
                if (parts.length > 1) {
                    String[] c = parts[1].split(",");
                    at = new BlockPos(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]));
                }
                // arg "hud": keep the HUD (action bar messages) in the shot
                mc.options.hideGui = !arg.equals("hud");
                BlockPos target = at;
                if (arg.equals("item")) schedule(40, ShowcaseCapture::useHeldItem);
                else schedule(40, () -> useBlock(target));
                schedule(60, () -> {
                    if (arg.startsWith("s") && mc.player != null && mc.player.containerMenu instanceof RackMenu rack) {
                        PacketDistributor.sendToServer(new OpenServerPayload(rack.containerId, Integer.parseInt(arg.substring(1))));
                    } else if (arg.equals("craft") && mc.screen instanceof TerminalScreen terminal) {
                        terminal.setCraftMode(true);
                    } else if (arg.equals("jobs") && mc.screen instanceof TerminalScreen terminal) {
                        terminal.showJobs();
                    } else if (arg.startsWith("tab") && mc.screen instanceof com.gitgaming.datacenter.client.screen.SanScreen san) {
                        san.selectTab(Integer.parseInt(arg.substring(3)));
                    }
                });
                // park the cursor in a corner so no tooltip covers the screenshot, or ("hover<n>") over slot n
                if (arg.startsWith("hover")) schedule(100, () -> hoverSlot(Integer.parseInt(arg.substring(5))));
                else schedule(100, ShowcaseCapture::parkCursor);
                schedule(110, () -> {
                    // which screen the click opened, for scripted checks (tools/mptest.sh)
                    Datacenter.LOGGER.info("Showcase {}: screen {}", name, mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
                    shoot(name);
                });
                schedule(120, () -> {
                    if (mc.player != null) mc.player.closeContainer();
                });
            }
        }
    }

    private static void onTick(ClientTickEvent.Post event) {
        tick++;
        Iterator<Task> it = TASKS.iterator();
        List<Task> due = new ArrayList<>();
        while (it.hasNext()) {
            Task t = it.next();
            if (t.dueTick <= tick) {
                due.add(t);
                it.remove();
            }
        }
        due.forEach(t -> t.action.run());
    }

    private static void schedule(int delay, Runnable action) {
        TASKS.add(new Task(tick + delay, action));
    }

    /** Uses the item in the main hand (Wireless Terminal). */
    private static void useHeldItem() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.gameMode != null) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    private static void useBlock(BlockPos at) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        HitResult hit = at == null ? mc.hitResult
                : new BlockHitResult(Vec3.atCenterOf(at), Direction.NORTH, at, false);
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, bhr);
        } else {
            Datacenter.LOGGER.warn("Showcase: no block targeted");
        }
    }

    /** Moves the GUI mouse position to the top-left corner (dev-only screenshot helper). */
    private static void parkCursor() {
        moveCursor(2, 2);
    }

    /** Puts the mouse over a slot of the open container screen, so the shot shows its tooltip. */
    private static void hoverSlot(int index) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s)
                || index >= s.getMenu().slots.size()) return;
        net.minecraft.world.inventory.Slot slot = s.getMenu().slots.get(index);
        double scale = mc.getWindow().getGuiScale();
        moveCursor((s.getGuiLeft() + slot.x + 8) * scale, (s.getGuiTop() + slot.y + 8) * scale);
    }

    private static void moveCursor(double x, double y) {
        Minecraft mc = Minecraft.getInstance();
        org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(), x, y);
        try {
            java.lang.reflect.Field fx = net.minecraft.client.MouseHandler.class.getDeclaredField("xpos");
            java.lang.reflect.Field fy = net.minecraft.client.MouseHandler.class.getDeclaredField("ypos");
            fx.setAccessible(true);
            fy.setAccessible(true);
            fx.setDouble(mc.mouseHandler, x);
            fy.setDouble(mc.mouseHandler, y);
        } catch (ReflectiveOperationException e) {
            Datacenter.LOGGER.warn("Showcase: could not move the cursor", e);
        }
    }

    private static void shoot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(),
                msg -> Datacenter.LOGGER.info("Showcase screenshot: {}", msg.getString()));
    }
}
