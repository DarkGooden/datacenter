package com.gitgaming.datacenter.client;

import com.gitgaming.datacenter.Datacenter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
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
            } else if (word.startsWith("GUI_")) {
                String name = word.toLowerCase(Locale.ROOT);
                mc.options.hideGui = true;
                schedule(40, ShowcaseCapture::useTargetBlock);
                schedule(90, () -> shoot(name));
                schedule(100, () -> {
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

    private static void useTargetBlock() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, bhr);
        } else {
            Datacenter.LOGGER.warn("Showcase: no block targeted");
        }
    }

    private static void shoot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(),
                msg -> Datacenter.LOGGER.info("Showcase screenshot: {}", msg.getString()));
    }
}
