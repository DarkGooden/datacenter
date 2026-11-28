package com.gitgaming.datacenter.client.render;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.NocDisplayBlock;
import com.gitgaming.datacenter.block.entity.NocDisplayBlockEntity;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Draws the live NOC dashboard on the display: status, energy, storage, CPU, RAM/cache, racks, temperature and
 * jobs on the left, CPU-load and temperature history graphs on the right. Everything is full-bright.
 */
public class NocDisplayRenderer implements BlockEntityRenderer<NocDisplayBlockEntity> {
    private static final ResourceLocation WHITE = Datacenter.id("textures/block/led.png");
    /** Screen in text units (the font is ~9 units tall). */
    private static final float W = 200, H = 162;
    private static final int BG = 0xFF071019, PANEL = 0xFF0E1A26, ACCENT = 0xFF2FD4FF, TEXT = 0xFFE3E8EE,
            DIM = 0xFF7F8EA0, GREEN = 0xFF40FF60, ORANGE = 0xFFFF9A20, RED = 0xFFFF4545;

    private final Font font;
    /** Text is drawn after all quads: switching render types mid-way would close the quad buffer. */
    private final java.util.List<Runnable> pendingText = new java.util.ArrayList<>();

    public NocDisplayRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(NocDisplayBlockEntity display, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Direction facing = display.getBlockState().getValue(NocDisplayBlock.FACING);
        NetworkStats s = display.getStats();
        long time = display.getLevel() == null ? 0 : display.getLevel().getGameTime();

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-(facing.toYRot() + 180f)));
        pose.translate(-0.5, 0, -0.5);
        // top-left corner of the screen as seen from the front, then text space (x right, y down, +z toward viewer)
        pose.translate(15.25f / 16f, 14.25f / 16f, 12.95f / 16f);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        float scale = (14.5f / 16f) / W;
        pose.scale(scale, -scale, scale);

        Matrix4f m = pose.last().pose();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        rect(vc, pose, 0, 0, W, H, -0.6f, BG);

        // header
        rect(vc, pose, 0, 0, W, 14, -0.5f, PANEL);
        text(buffers, m, "NOC · DATACENTER", 4, 3, ACCENT);
        String status = Component.translatable(s.online() ? "gui.datacenter.status.online" : "gui.datacenter.status.offline").getString();
        boolean blink = !s.online() && (time / 10) % 2 == 0;
        text(buffers, m, status, W - 4 - font.width(status), 3, s.online() ? GREEN : blink ? RED : 0xFF601818);

        // left column: metrics with bars
        float y = 20;
        y = metric(vc, pose, buffers, m, tr("gui.datacenter.noc.energy"), pct(s.energy(), s.energyCapacity()), y, 0xFFE0C23F);
        y = metric(vc, pose, buffers, m, tr("gui.datacenter.noc.storage"), pct(s.used(), s.capacity()), y, ACCENT);
        y = metric(vc, pose, buffers, m, tr("gui.datacenter.noc.cpu") + " " + s.cores() + "c", s.cpuLoad(), y, GREEN);
        y = metric(vc, pose, buffers, m, "Cache (" + DriveItem.fmt(s.ramGb()) + "G)", s.cacheHit(), y, 0xFFB070FF);
        y += 2;
        text(buffers, m, tr("gui.datacenter.noc.racks") + " " + s.racks(), 4, y, DIM);
        text(buffers, m, tr("gui.datacenter.noc.servers") + " " + s.servers(), 52, y, DIM);
        y += 12;
        text(buffers, m, tr("gui.datacenter.noc.items") + " " + DriveItem.fmt(s.used()) + " / " + DriveItem.fmt(s.capacity()), 4, y, DIM);
        y += 12;
        text(buffers, m, DriveItem.fmt(s.usage() + s.facility()) + " FE/t", 4, y, DIM);
        if (s.pue() > 0) {
            String pue = String.format(java.util.Locale.ROOT, "PUE %.2f", s.pueValue());
            int pc = s.pue() <= 130 ? GREEN : s.pue() <= 160 ? 0xFFE0C23F : s.pue() <= 200 ? ORANGE : RED;
            text(buffers, m, pue, 100 - font.width(pue), y, pc);
        }
        y += 12;
        String jobs = s.jobs() == 0 ? tr("gui.datacenter.craft.idle") : tr("gui.datacenter.noc.jobs") + " " + s.jobs() + " · " + s.jobProgress() + "%";
        text(buffers, m, jobs, 4, y, s.jobs() == 0 ? DIM : ACCENT);

        // right column: graphs
        graph(vc, pose, buffers, m, tr("gui.datacenter.noc.cpu_history") + " " + s.cpuLoad() + "%", display.getCpuHistory(), 100, 20, GREEN);
        int temp = s.maxTemp();
        int tempColor = temp < 50 ? GREEN : temp < 70 ? 0xFFE0C23F : temp < 100 ? ORANGE : RED;
        graph(vc, pose, buffers, m, temp + "°C max", display.getTempHistory(), 110, 92, tempColor);
        pendingText.forEach(Runnable::run);
        pendingText.clear();
        pose.popPose();
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    private static int pct(long value, long max) {
        return max <= 0 ? 0 : (int) Math.min(100, value * 100 / max);
    }

    private float metric(VertexConsumer vc, PoseStack pose, MultiBufferSource buffers, Matrix4f m, String label, int percent,
                         float y, int color) {
        text(buffers, m, label, 4, y, TEXT);
        String p = percent + "%";
        text(buffers, m, p, 100 - font.width(p), y, color);
        rect(vc, pose, 4, y + 10, 100, y + 13, -0.4f, 0xFF1A2A38);
        rect(vc, pose, 4, y + 10, 4 + 96 * Math.min(100, percent) / 100f, y + 13, -0.3f, color);
        return y + 17;
    }

    private void graph(VertexConsumer vc, PoseStack pose, MultiBufferSource buffers, Matrix4f m, String label, byte[] history,
                       int max, float y, int color) {
        float x0 = 110, x1 = W - 4, top = y + 11, bottom = y + 64;
        text(buffers, m, label, x1 - font.width(label), y, DIM);
        rect(vc, pose, x0, top, x1, bottom, -0.5f, PANEL);
        for (int g = 1; g < 4; g++) {
            float gy = top + g * (bottom - top) / 4f;
            rect(vc, pose, x0, gy, x1, gy + 0.5f, -0.45f, 0xFF16283A);
        }
        float bw = (x1 - x0) / history.length;
        for (int i = 0; i < history.length; i++) {
            float v = Math.max(0, Math.min(1, (history[i] & 0xFF) / (float) max));
            if (v <= 0) continue;
            float bx = x0 + i * bw;
            rect(vc, pose, bx, bottom - (bottom - top) * v, bx + bw * 0.8f, bottom, -0.4f, color);
        }
    }

    private void text(MultiBufferSource buffers, Matrix4f m, String s, float x, float y, int color) {
        Matrix4f copy = new Matrix4f(m);
        pendingText.add(() -> font.drawInBatch(s, x, y, color, false, copy, buffers, Font.DisplayMode.POLYGON_OFFSET, 0,
                LightTexture.FULL_BRIGHT));
    }

    private static void rect(VertexConsumer vc, PoseStack pose, float x0, float y0, float x1, float y1, float z, int argb) {
        PoseStack.Pose p = pose.last();
        int a = (argb >>> 24) & 0xFF, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        vertex(vc, p, x0, y0, z, r, g, b, a);
        vertex(vc, p, x0, y1, z, r, g, b, a);
        vertex(vc, p, x1, y1, z, r, g, b, a);
        vertex(vc, p, x1, y0, z, r, g, b, a);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, int r, int g, int b, int a) {
        vc.addVertex(p, x, y, z).setColor(r, g, b, a).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 0, 1);
    }
}
