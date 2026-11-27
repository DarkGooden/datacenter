package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.machine.ModeCondition;
import com.gitgaming.datacenter.machine.ProcessingRecipe;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Datacenter.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Datacenter.MODID);
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Datacenter.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ProcessingRecipe>> PROCESSING =
            TYPES.register("processing", () -> RecipeType.simple(Datacenter.id("processing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ProcessingRecipe>> PROCESSING_SERIALIZER =
            SERIALIZERS.register("processing", () -> new RecipeSerializer<>() {
                @Override
                public MapCodec<ProcessingRecipe> codec() {
                    return ProcessingRecipe.CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipe> streamCodec() {
                    return ProcessingRecipe.STREAM_CODEC;
                }
            });

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<ModeCondition>> MODE_CONDITION =
            CONDITIONS.register("mode", () -> ModeCondition.CODEC);

    private ModRecipes() {}
}
