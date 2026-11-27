package com.gitgaming.datacenter.client.render;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.ServerRackBlock;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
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
import net.minecraft.world.phys.AABB;

/**
 * Draws the servers mounted in the two-block cabinet and their per-bay activity LEDs, behind the glass door.
 * <p>
 * Works in "front texture pixels": the cabinet front is a 32x64 image (32 px per block, y = 0 at the top of the
 * upper block), laid out as in tools/generate_assets.py. Slot 0 is the top server, slot 7 the bottom one.
 * Image x grows to the viewer's right, which is model -x on a north-facing front.
 */
public class RackRenderer implements BlockEntityRenderer<ServerRackBlockEntity> {
    private static final ResourceLocation WHITE = Datacenter.id("textures/block/led.png");
    private static final ResourceLocation SERVERS = Datacenter.id("textures/block/rack_servers.png");
    private static final float PX = 1f / 32f;
    /** Server bezels sit just in front of the cabinet interior (z = 1/16); LEDs slightly in front of them. */
    private static final float Z_FACE = 0.95f / 16f, Z_LED = 0.9f / 16f;
    private static final int SERVER_X0 = 4, SERVER_Y0 = 8, SERVER_W = 24, SERVER_H = 6;

    /** LED positions inside a 24x6 bezel, per drive tier (HDD, SSD, NVMe). */
    private static final int[][][] BAY_LEDS = {bays(4, 2, 5, 3, 3, 1), bays(7, 1, 3, 0, 1, 4), bays(10, 1, 2, 0, 0, 4),
            new int[0][]};

    public RackRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static int[][] bays(int cols, int rows, int stepX, int stepY, int ledDx, int ledDy) {
        int[][] out = new int[cols * rows][];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) out[r * cols + c] = new int[]{2 + c * stepX + ledDx, 1 + r * stepY + ledDy};
        }
        return out;
    }

    @Override
    public AABB getRenderBoundingBox(ServerRackBlockEntity rack) {
        BlockPos p = rack.getBlockPos();
        return new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 2, p.getZ() + 1);
    }

    @Override
    public void render(ServerRackBlockEntity rack, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Level level = rack.getLevel();
        if (level == null) return;
        Direction facing = rack.getBlockState().getValue(ServerRackBlock.FACING);
        BlockPos pos = rack.getBlockPos();
        int lightLower = LevelRenderer.getLightColor(level, pos.relative(facing));
        int lightUpper = LevelRenderer.getLightColor(level, pos.above().relative(facing));
        long time = level.getGameTime();
        long seed = pos.asLong();
        ServerRackBlockEntity.Status status = rack.clientStatus();

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-(facing.toYRot() + 180f)));
        pose.translate(-0.5, 0, -0.5);
        PoseStack.Pose p = pose.last();

        // server bezels, lit by the world
        VertexConsumer faces = buffers.getBuffer(RenderType.entityCutoutNoCull(SERVERS));
        for (int slot = 0; slot < ServerRackBlockEntity.SLOTS; slot++) {
            if (!rack.clientPresent(slot)) continue;
            int tier = rack.clientFace(slot);
            int y = SERVER_Y0 + slot * SERVER_H;
            int light = slot < 4 ? lightUpper : lightLower;
            rect(faces, p, SERVER_X0, y, SERVER_W, SERVER_H, Z_FACE, 0xFFFFFFFF, light,
                    0, tier * SERVER_H / 32f, SERVER_W / 32f, (tier + 1) * SERVER_H / 32f);
        }

        // LEDs, always full-bright
        VertexConsumer leds = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for (int slot = 0; slot < ServerRackBlockEntity.SLOTS; slot++) {
            if (!rack.clientPresent(slot)) continue;
            int tier = rack.clientFace(slot);
            int x0 = SERVER_X0, y0 = SERVER_Y0 + slot * SERVER_H;
            boolean booted = rack.clientBooted(slot);
            led(leds, p, x0, y0 + 1, booted ? serverLed(status, time, rack.clientOverclock(slot)) : 0xFFFF9A20);
            if (!booted) continue; // no CPU or RAM: the drive bays stay dark
            boolean active = rack.clientActive(slot);
            int[][] bays = BAY_LEDS[tier];
            for (int b = 0; b < bays.length; b++) {
                led(leds, p, x0 + bays[b][0], y0 + bays[b][1], bayLed(status, active, time, slot * 16 + b, seed));
            }
        }
        // top-of-rack switch: link lights on the upper port row
        if (status != ServerRackBlockEntity.Status.OFFLINE) {
            for (int x = 6; x < 22; x += 2) {
                boolean blink = flicker(time, 200 + x, seed);
                led(leds, p, x, 4, blink ? 0xFF0E3A14 : 0xFF40FF60);
            }
        }
        pose.popPose();
    }

    /** Server health LED on the left rack ear. */
    private static int serverLed(ServerRackBlockEntity.Status status, long time, boolean overclock) {
        return switch (status) {
            case OFFLINE -> 0xFF101418;
            case ONLINE -> overclock ? 0xFFFF40D0 : 0xFF2F8CFF;
            case THROTTLED -> 0xFFFF9A20;
            case CRITICAL -> (time / 5) % 2 == 0 ? 0xFFFF2020 : 0xFF400808;
        };
    }

    /** Drive bay LED: steady while idle, flickering during reads/writes. */
    private static int bayLed(ServerRackBlockEntity.Status status, boolean active, long time, int bay, long seed) {
        return switch (status) {
            case OFFLINE -> 0xFF0C1010;
            case CRITICAL -> (time / 5) % 2 == 0 ? 0xFFFF2020 : 0xFF400808;
            case THROTTLED -> active && flicker(time, bay, seed) ? 0xFF402000 : 0xFFFF9A20;
            case ONLINE -> active && flicker(time, bay, seed) ? 0xFF0C3012 : 0xFF40FF60;
        };
    }

    /** Irregular on/off pattern that looks like disk I/O. */
    private static boolean flicker(long time, int bay, long seed) {
        long h = (time / 2) * 0x9E3779B97F4A7C15L + bay * 0xC2B2AE3D27D4EB4FL + seed;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 3) == 0;
    }

    private static void led(VertexConsumer vc, PoseStack.Pose p, int x, int y, int argb) {
        rect(vc, p, x, y, 1, 1, Z_LED, argb, LightTexture.FULL_BRIGHT, 0, 0, 1, 1);
    }

    /** A rectangle given in front-texture pixels (x right, y down from the top of the cabinet), facing north. */
    private static void rect(VertexConsumer vc, PoseStack.Pose p, int x, int y, int w, int h, float z, int argb,
                             int light, float u0, float v0, float u1, float v1) {
        float mx0 = 1f - (x + w) * PX, mx1 = 1f - x * PX;
        float my1 = 2f - y * PX, my0 = 2f - (y + h) * PX;
        int a = (argb >>> 24) & 0xFF, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        // image-left (u0) is at model +x when seen from the north
        vertex(vc, p, mx1, my0, z, u0, v1, r, g, b, a, light);
        vertex(vc, p, mx0, my0, z, u1, v1, r, g, b, a, light);
        vertex(vc, p, mx0, my1, z, u1, v0, r, g, b, a, light);
        vertex(vc, p, mx1, my1, z, u0, v0, r, g, b, a, light);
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
