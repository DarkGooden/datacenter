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
 * A processing pattern: what one run of a machine takes (items and fluids) and what it gives back (items). Kept on
 * a Processing Pattern item; a Pattern Provider runs it in the machine it faces. The first output is the one
 * autocrafting plans with; the others are by-products, collected too.
 */
public record Pattern(List<ItemStack> inputs, List<FluidStack> fluids, List<ItemStack> outputs) {
    public static final int MAX_INPUTS = 9, MAX_FLUIDS = 3, MAX_OUTPUTS = 3, MAX_FLUID_MB = 32_000;
    public static final String ID_PREFIX = "pattern/";

    public static final Codec<Pattern> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.listOf().optionalFieldOf("inputs", List.of()).forGetter(Pattern::inputs),
            FluidStack.CODEC.listOf().optionalFieldOf("fluids", List.of()).forGetter(Pattern::fluids),
            ItemStack.CODEC.listOf().optionalFieldOf("outputs", List.of()).forGetter(Pattern::outputs)
    ).apply(i, Pattern::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Pattern> STREAM_CODEC = StreamCodec.composite(
            ItemStack.LIST_STREAM_CODEC, Pattern::inputs,
            FluidStack.STREAM_CODEC.apply(ByteBufCodecs.list()), Pattern::fluids,
            ItemStack.LIST_STREAM_CODEC, Pattern::outputs,
            Pattern::new);

    public Pattern {
        inputs = List.copyOf(inputs);
        fluids = List.copyOf(fluids);
        outputs = List.copyOf(outputs);
    }

    /** True when it takes something and gives something. */
    public boolean valid() {
        return (!inputs.isEmpty() || !fluids.isEmpty()) && !outputs.isEmpty();
    }

    public ItemStack primary() {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0);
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
                && fluidsMatch(fluids, p.fluids);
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
        return h;
    }
}
