package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Datacenter.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.datacenter"))
                    .icon(() -> new ItemStack(ModItems.SERVER_RACK.get()))
                    .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(e -> {
                        if (e != ModItems.FLUID_DROP) output.accept(e.get());
                    }))
                    .build());

    private ModCreativeTabs() {}
}
