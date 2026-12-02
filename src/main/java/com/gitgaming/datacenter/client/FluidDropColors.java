package com.gitgaming.datacenter.client;

import com.gitgaming.datacenter.registry.ModItems;
import com.gitgaming.datacenter.storage.FluidUnits;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Tints the fluid drop with its fluid: the fluid's tint (water, modded fluids), or, for an untinted fluid such as
 * lava, the average colour of its still texture.
 */
public final class FluidDropColors {
    private static final Map<Fluid, Integer> TEXTURE_COLORS = new HashMap<>();

    private FluidDropColors() {
    }

    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> layer == 0 ? color(stack) : -1, ModItems.FLUID_DROP.get());
    }

    private static int color(ItemStack stack) {
        FluidStack fluid = FluidUnits.fluid(stack, 1000);
        if (fluid.isEmpty()) return -1;
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        int tint = ext.getTintColor(fluid);
        if ((tint & 0xFFFFFF) != 0xFFFFFF) return tint | 0xFF000000;
        return TEXTURE_COLORS.computeIfAbsent(fluid.getFluid(), f -> average(ext, fluid));
    }

    private static int average(IClientFluidTypeExtensions ext, FluidStack fluid) {
        try {
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ext.getStillTexture(fluid));
            var image = sprite.contents();
            int w = image.width(), h = Math.min(image.height(), w);
            long r = 0, g = 0, b = 0, n = 0;
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    int abgr = image.getOriginalImage().getPixelRGBA(x, y);
                    if (((abgr >>> 24) & 0xFF) < 16) continue;
                    r += abgr & 0xFF;
                    g += (abgr >> 8) & 0xFF;
                    b += (abgr >> 16) & 0xFF;
                    n++;
                }
            }
            if (n == 0) return -1;
            return 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
        } catch (RuntimeException e) {
            return -1;
        }
    }
}
