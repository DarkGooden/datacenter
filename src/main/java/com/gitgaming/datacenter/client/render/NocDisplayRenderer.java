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
    private static final float W = 128, H = 104;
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
        rect(vc, pose, 0, 0, W, 12, -0.5f, PANEL);
        text(buffers, m, "NOC · DATACENTER", 3, 2, ACCENT);
        String status = Component.translatable(s.online() ? "gui.datacenter.status.online" : "gui.datacenter.status.offline").getString();
        boolean blink = !s.online() && (time / 10) % 2 == 0;
        text(buffers, m, status, W - 3 - font.width(status), 2, s.online() ? GREEN : blink ? RED : 0xFF601818);

        // left column: metrics with bars
        float y = 15;
        y = metric(vc, pose, buffers, m, tr("gui.datacenter.noc.energy"), pct(s.energy(), s.energyCapacity()), y, 0xFFE0C23F);
        y = metric(vc, pose, buffers, m, tr("gui.datacenter.noc.storage"), pct(s.used(), s.capacity()), y, ACCENT);
        y = metric(vc, pose, buffers, m, tr("gui.datacenter.noc.cpu") + " " + s.cores() + "c", s.cpuLoad(), y, GREEN);
        y = metric(vc, pose, buffers, m, "RAM " + s.ramGb() + "G · cache", s.cacheHit(), y, 0xFFB070FF);
        text(buffers, m, tr("gui.datacenter.noc.racks") + " " + s.racks() + " · " + tr("gui.datacenter.noc.servers") + " " + s.servers(),
                3, y, DIM);
        y += 10;
        text(buffers, m, tr("gui.datacenter.noc.items") + " " + DriveItem.fmt(s.used()) + " / " + DriveItem.fmt(s.capacity()), 3, y, DIM);
        y += 10;
        String jobs = s.jobs() == 0 ? tr("gui.datacenter.craft.idle") : tr("gui.datacenter.noc.jobs") + " " + s.jobs() + " · " + s.jobProgress() + "%";
        text(buffers, m, jobs, 3, y, s.jobs() == 0 ? DIM : ACCENT);

        // right column: graphs
        graph(vc, pose, buffers, m, tr("gui.datacenter.noc.cpu_history"), display.getCpuHistory(), 100, 15, GREEN);
        int temp = s.maxTemp();
        int tempColor = temp < 50 ? GREEN : temp < 70 ? 0xFFE0C23F : temp < 100 ? ORANGE : RED;
        graph(vc, pose, buffers, m, temp + "°C max", display.getTempHistory(), 110, 59, tempColor);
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
        text(buffers, m, label, 3, y, TEXT);
        String p = percent + "%";
        text(buffers, m, p, 66 - font.width(p), y, color);
        rect(vc, pose, 3, y + 9, 66, y + 11, -0.4f, 0xFF1A2A38);
        rect(vc, pose, 3, y + 9, 3 + 63 * Math.min(100, percent) / 100f, y + 11, -0.3f, color);
        return y + 14;
    }

    private void graph(VertexConsumer vc, PoseStack pose, MultiBufferSource buffers, Matrix4f m, String label, byte[] history,
                       int max, float y, int color) {
        float x0 = 71, x1 = W - 3, top = y + 10, bottom = y + 40;
        text(buffers, m, label, x0, y, DIM);
        rect(vc, pose, x0, top, x1, bottom, -0.5f, PANEL);
        for (int g = 1; g < 4; g++) rect(vc, pose, x0, top + g * 7.5f, x1, top + g * 7.5f + 0.4f, -0.45f, 0xFF16283A);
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
