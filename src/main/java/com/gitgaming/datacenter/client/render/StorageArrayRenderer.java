package com.gitgaming.datacenter.client.render;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.StorageArrayBlock;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity.Status;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import static com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity.*;

/**
 * Draws the drive sleds of a storage array shelf and their LEDs on the front face. Works in front-texture pixels
 * (32x32, y = 0 at the top): 4 columns x 3 rows of 6x8 bays starting at (2, 3), as in tools/generate_assets.py.
 */
public class StorageArrayRenderer implements BlockEntityRenderer<StorageArrayBlockEntity> {
    private static final ResourceLocation WHITE = Datacenter.id("textures/block/led.png");
    private static final float PX = 1f / 32f;
    private static final float Z_SLED = -0.004f, Z_DETAIL = -0.006f, Z_LED = -0.008f;
    public static final int BAY_X0 = 2, BAY_Y0 = 3, BAY_W = 6, BAY_H = 8, BAY_DX = 7, BAY_DY = 9, COLS = 4;

    public StorageArrayRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(StorageArrayBlockEntity array, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Level level = array.getLevel();
        if (level == null) return;
        Direction facing = array.getBlockState().getValue(StorageArrayBlock.FACING);
        BlockPos pos = array.getBlockPos();
        int light = LevelRenderer.getLightColor(level, pos.relative(facing));
        long time = level.getGameTime();
        long seed = pos.asLong();
        Status status = array.clientStatus();

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-(facing.toYRot() + 180f)));
        pose.translate(-0.5, 0, -0.5);
        PoseStack.Pose p = pose.last();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));

        for (int b = 0; b < BAYS; b++) {
            int state = array.clientBayState(b);
            if (state == BAY_EMPTY) continue;
            int x = BAY_X0 + (b % COLS) * BAY_DX, y = BAY_Y0 + (b / COLS) * BAY_DY;
            DriveTier tier = DriveTier.values()[array.clientBayTier(b)];
            // sled: dark carrier, vent slots, handle, coloured tier label
            rect(vc, p, x, y, BAY_W, BAY_H, Z_SLED, 0xFF2B2F35, light);
            for (int vy = y + 3; vy < y + 6; vy += 2) rect(vc, p, x + 1, vy, BAY_W - 2, 1, Z_DETAIL, 0xFF16181C, light);
            rect(vc, p, x + 1, y + BAY_H - 2, BAY_W - 2, 1, Z_DETAIL, 0xFF6A7078, light);
            rect(vc, p, x, y + BAY_H - 1, BAY_W, 1, Z_DETAIL, tier.color(), light);
            // LEDs: status (left) and activity (right)
            led(vc, p, x + 1, y + 1, statusLed(status, state, time));
            boolean busy = array.clientActive() && (state == BAY_OK || state == BAY_REBUILDING) && flicker(time, b, seed);
            led(vc, p, x + 4, y + 1, status == Status.OFFLINE ? 0xFF0C1010 : busy ? 0xFF0C3012 : (state == BAY_OK || state == BAY_REBUILDING) ? 0xFF40FF60 : 0xFF0C1010);
        }
        // shelf health LED on the bottom strip
        led(vc, p, 27, 29, switch (status) {
            case OFFLINE -> 0xFF101418;
            case NO_ARRAY -> 0xFF5E6B78;
            case OPTIMAL -> 0xFF2F8CFF;
            case DEGRADED, REBUILDING -> (time / 10) % 2 == 0 ? 0xFFFF9A20 : 0xFF402000;
            case FAILED -> 0xFFFF2020;
            case CRITICAL -> (time / 5) % 2 == 0 ? 0xFFFF2020 : 0xFF400808;
        });
        pose.popPose();
    }

    private static int statusLed(Status status, int bay, long time) {
        if (status == Status.OFFLINE) return 0xFF0C1010;
        if (status == Status.CRITICAL) return (time / 5) % 2 == 0 ? 0xFFFF2020 : 0xFF400808;
        return switch (bay) {
            case BAY_OK -> status == Status.FAILED ? 0xFFFF2020 : 0xFF2F8CFF;
            case BAY_REBUILDING -> (time / 6) % 2 == 0 ? 0xFFFF9A20 : 0xFF402000;
            case BAY_SPARE -> 0xFFE3E8EE;
            default -> 0xFFFF2020;
        };
    }

    private static boolean flicker(long time, int bay, long seed) {
        long h = (time / 2) * 0x9E3779B97F4A7C15L + bay * 0xC2B2AE3D27D4EB4FL + seed;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 3) == 0;
    }

    private static void led(VertexConsumer vc, PoseStack.Pose p, int x, int y, int argb) {
        rect(vc, p, x, y, 1, 1, Z_LED, argb, LightTexture.FULL_BRIGHT);
    }

    /** A rectangle in front-texture pixels on the north face (image x grows towards model -x). */
    private static void rect(VertexConsumer vc, PoseStack.Pose p, int x, int y, int w, int h, float z, int argb, int light) {
        float mx0 = 1f - (x + w) * PX, mx1 = 1f - x * PX;
        float my1 = 1f - y * PX, my0 = 1f - (y + h) * PX;
        int a = (argb >>> 24) & 0xFF, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        vertex(vc, p, mx1, my0, z, 0, 1, r, g, b, a, light);
        vertex(vc, p, mx0, my0, z, 1, 1, r, g, b, a, light);
        vertex(vc, p, mx0, my1, z, 1, 0, r, g, b, a, light);
        vertex(vc, p, mx1, my1, z, 0, 0, r, g, b, a, light);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float u, float v,
                               int r, int g, int b, int a, int light) {
        vc.addVertex(p, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(p, 0, 0, -1);
    }
}
