package com.gitgaming.datacenter.crafting;

import com.gitgaming.datacenter.Datacenter;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * A processing pattern: what one run of a machine takes (items and fluids) and what it gives back (items and
 * fluids). Kept on a Processing Pattern item; a Pattern Provider runs it in the machine it faces. The first item
 * output is the one autocrafting plans with (the first fluid output when there is no item output); the others are
 * by-products, collected too. A pattern that gives a fluid also makes that fluid when another recipe needs it.
 */
public record Pattern(List<ItemStack> inputs, List<FluidStack> fluids, List<ItemStack> outputs, List<FluidStack> fluidOutputs) {
    public static final int MAX_INPUTS = 9, MAX_FLUIDS = 3, MAX_OUTPUTS = 3, MAX_FLUID_MB = 32_000;
    public static final String ID_PREFIX = "pattern/";

    public static final Codec<Pattern> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.listOf().optionalFieldOf("inputs", List.of()).forGetter(Pattern::inputs),
            FluidStack.CODEC.listOf().optionalFieldOf("fluids", List.of()).forGetter(Pattern::fluids),
            ItemStack.CODEC.listOf().optionalFieldOf("outputs", List.of()).forGetter(Pattern::outputs),
            FluidStack.CODEC.listOf().optionalFieldOf("fluid_outputs", List.of()).forGetter(Pattern::fluidOutputs)
    ).apply(i, Pattern::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Pattern> STREAM_CODEC = StreamCodec.composite(
            ItemStack.LIST_STREAM_CODEC, Pattern::inputs,
            FluidStack.STREAM_CODEC.apply(ByteBufCodecs.list()), Pattern::fluids,
            ItemStack.LIST_STREAM_CODEC, Pattern::outputs,
            FluidStack.STREAM_CODEC.apply(ByteBufCodecs.list()), Pattern::fluidOutputs,
            Pattern::new);

    public Pattern {
        inputs = List.copyOf(inputs);
        fluids = List.copyOf(fluids);
        outputs = List.copyOf(outputs);
        fluidOutputs = List.copyOf(fluidOutputs);
    }

    public Pattern(List<ItemStack> inputs, List<FluidStack> fluids, List<ItemStack> outputs) {
        this(inputs, fluids, outputs, List.of());
    }

    /** True when it takes something and gives something. */
    public boolean valid() {
        return (!inputs.isEmpty() || !fluids.isEmpty()) && (!outputs.isEmpty() || !fluidOutputs.isEmpty());
    }

    /** The first item output (empty when the pattern only gives fluids). */
    public ItemStack primary() {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0);
    }

    /** What a run counts as done by: the first item output, else the first fluid output (as its template). */
    public boolean makesItem() {
        return !outputs.isEmpty();
    }

    /** mB of {@code fluid} one run gives (0 if it gives none). */
    public int fluidOut(FluidStack fluid) {
        int n = 0;
        for (FluidStack f : fluidOutputs) if (FluidStack.isSameFluidSameComponents(f, fluid)) n += f.getAmount();
        return n;
    }

    /** The id autocrafting jobs use for this pattern's steps: the same for every copy of the same pattern. */
    public ResourceLocation id() {
        StringBuilder b = new StringBuilder();
        for (ItemStack s : inputs) key(b.append('i'), s);
        for (FluidStack f : fluids) {
            b.append('f').append(BuiltInRegistries.FLUID.getKey(f.getFluid())).append('*').append(f.getAmount())
                    .append(f.getComponentsPatch());
        }
        for (ItemStack s : outputs) key(b.append('o'), s);
        for (FluidStack f : fluidOutputs) {
            b.append('g').append(BuiltInRegistries.FLUID.getKey(f.getFluid())).append('*').append(f.getAmount())
                    .append(f.getComponentsPatch());
        }
        String text = b.toString();
        long h = 1125899906842597L;
        for (int i = 0; i < text.length(); i++) h = 31 * h + text.charAt(i);
        return Datacenter.id(ID_PREFIX + Long.toHexString(h));
    }

    private static void key(StringBuilder b, ItemStack s) {
        b.append(BuiltInRegistries.ITEM.getKey(s.getItem())).append('*').append(s.getCount()).append(s.getComponentsPatch());
    }

    public static boolean isPatternId(ResourceLocation id) {
        return id.getNamespace().equals(Datacenter.MODID) && id.getPath().startsWith(ID_PREFIX);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Pattern p && ItemStack.listMatches(inputs, p.inputs) && ItemStack.listMatches(outputs, p.outputs)
                && fluidsMatch(fluids, p.fluids) && fluidsMatch(fluidOutputs, p.fluidOutputs);
    }

    private static boolean fluidsMatch(List<FluidStack> a, List<FluidStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!FluidStack.matches(a.get(i), b.get(i))) return false;
        return true;
    }

    @Override
    public int hashCode() {
        int h = ItemStack.hashStackList(inputs) * 31 + ItemStack.hashStackList(outputs);
        for (FluidStack f : fluids) h = h * 31 + FluidStack.hashFluidAndComponents(f) * 7 + f.getAmount();
        for (FluidStack f : fluidOutputs) h = h * 37 + FluidStack.hashFluidAndComponents(f) * 11 + f.getAmount();
        return h;
    }
}
