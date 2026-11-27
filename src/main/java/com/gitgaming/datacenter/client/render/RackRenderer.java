package com.gitgaming.datacenter.client.render;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.ServerRackBlock;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.storage.DriveTier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * Draws the installed drives and their blinking activity LEDs on the rack front, behind the glass door.
 * Everything is drawn in model space where the front faces north (z = 0).
 */
public class RackRenderer implements BlockEntityRenderer<ServerRackBlockEntity> {
    private static final ResourceLocation WHITE = Datacenter.id("textures/block/led.png");
    /** Front plane of the drive bays: the rack body starts at z = 1px; draw just in front of it. */
    private static final float Z = 0.95f / 16f;

    public RackRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ServerRackBlockEntity rack, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Level level = rack.getLevel();
        if (level == null) return;
        Direction facing = rack.getBlockState().getValue(ServerRackBlock.FACING);
        int frontLight = LevelRenderer.getLightColor(level, rack.getBlockPos().relative(facing));
        long time = level.getGameTime();
        ServerRackBlockEntity.Status status = rack.clientStatus();

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-(facing.toYRot() + 180f)));
        pose.translate(-0.5, 0, -0.5);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        PoseStack.Pose p = pose.last();

        for (int slot = 0; slot < ServerRackBlockEntity.SLOTS; slot++) {
            float top = (14.5f - slot * 3.5f) / 16f;
            float bottom = top - 3f / 16f;
            int tier = rack.clientTier(slot);
            if (tier < 0) continue;

            // drive face, lit by the world
            int face = DriveTier.values()[tier].color();
            quad(vc, p, 2f / 16f, bottom, 11.5f / 16f, top, Z, face, frontLight);
            // handle groove
            quad(vc, p, 3f / 16f, bottom + 1.25f / 16f, 9f / 16f, bottom + 1.75f / 16f, Z - 0.01f / 16f,
                    darken(face), frontLight);

            // activity LED, always full-bright
            int led = ledColor(status, rack.clientActive(slot), time, slot, rack.getBlockPos().asLong());
            float ly = (top + bottom) / 2f;
            quad(vc, p, 12.25f / 16f, ly - 0.75f / 16f, 13.75f / 16f, ly + 0.75f / 16f, Z, led, LightTexture.FULL_BRIGHT);
        }

        // rack status LED in the top right corner
        quad(vc, p, 14.25f / 16f, 14f / 16f, 15.25f / 16f, 15f / 16f, Z, statusColor(status, time), LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    private static int ledColor(ServerRackBlockEntity.Status status, boolean active, long time, int slot, long seed) {
        return switch (status) {
            case OFFLINE -> 0xFF3A1010;
            case CRITICAL -> (time / 5) % 2 == 0 ? 0xFFFF2020 : 0xFF400808;
            case THROTTLED -> active && flicker(time, slot, seed) ? 0xFF402000 : 0xFFFF9A20;
            case ONLINE -> active && flicker(time, slot, seed) ? 0xFF0C3012 : 0xFF40FF60;
        };
    }

    private static int statusColor(ServerRackBlockEntity.Status status, long time) {
        return switch (status) {
            case OFFLINE -> 0xFF5A1010;
            case ONLINE -> 0xFF2FD4FF;
            case THROTTLED -> 0xFFFF9A20;
            case CRITICAL -> (time / 5) % 2 == 0 ? 0xFFFF2020 : 0xFF400808;
        };
    }

    /** Irregular on/off pattern that looks like disk I/O. */
    private static boolean flicker(long time, int slot, long seed) {
        long h = (time / 2) * 0x9E3779B97F4A7C15L + slot * 0xC2B2AE3D27D4EB4FL + seed;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 3) == 0;
    }

    private static int darken(int argb) {
        int r = ((argb >> 16) & 0xFF) * 6 / 10, g = ((argb >> 8) & 0xFF) * 6 / 10, b = (argb & 0xFF) * 6 / 10;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** Axis-aligned quad on the plane z, facing north (-z). */
    private static void quad(VertexConsumer vc, PoseStack.Pose p, float x0, float y0, float x1, float y1, float z,
                             int argb, int light) {
        int a = (argb >>> 24) & 0xFF, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        vertex(vc, p, x1, y0, z, 0, 1, r, g, b, a, light);
        vertex(vc, p, x0, y0, z, 1, 1, r, g, b, a, light);
        vertex(vc, p, x0, y1, z, 1, 0, r, g, b, a, light);
        vertex(vc, p, x1, y1, z, 0, 0, r, g, b, a, light);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float u, float v,
                               int r, int g, int b, int a, int light) {
        vc.addVertex(p, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(p, 0, 0, -1);
    }
}
