package com.gitgaming.datacenter.machine;

import com.gitgaming.datacenter.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * Recipe of one of the mod's machines (type {@code datacenter:processing}).
 * <pre>
 * { "type": "datacenter:processing", "machine": "crusher", "time": 100, "energy": 16,
 *   "inputs":  [ { "ingredient": { "tag": "c:raw_materials/tin" }, "count": 1 } ],
 *   "tool":    { "item": "datacenter:photomask_cpu" },          (optional: not consumed, takes 1 damage)
 *   "outputs": [ { "item": { "id": "datacenter:tin_dust", "count": 2 }, "chance": 1.0 } ],
 *   "binning": false,        (true: exactly one output, picked by weight + bonus * quality / 100)
 *   "stamp_quality": false,  (outputs get the multiblock's lithography quality)
 *   "carry_quality": false } (outputs copy the quality of the first input that has one)
 * </pre>
 */
public record ProcessingRecipe(MachineType machine, List<Input> inputs, Optional<Ingredient> tool, List<Output> outputs,
                               int time, int energy, boolean binning, boolean stampQuality, boolean carryQuality)
        implements Recipe<MachineInput> {

    public record Input(Ingredient ingredient, int count) {
        public static final Codec<Input> CODEC = RecordCodecBuilder.create(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Input::ingredient),
                Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Input::count)
        ).apply(i, Input::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Input> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Input::ingredient, ByteBufCodecs.VAR_INT, Input::count, Input::new);
    }

    public record Output(ItemStack item, float chance, int weight, int bonus) {
        public static final Codec<Output> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.fieldOf("item").forGetter(Output::item),
                Codec.floatRange(0f, 1f).optionalFieldOf("chance", 1f).forGetter(Output::chance),
                Codec.INT.optionalFieldOf("weight", 0).forGetter(Output::weight),
                Codec.INT.optionalFieldOf("bonus", 0).forGetter(Output::bonus)
        ).apply(i, Output::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Output> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Output::item, ByteBufCodecs.FLOAT, Output::chance,
                ByteBufCodecs.VAR_INT, Output::weight, ByteBufCodecs.VAR_INT, Output::bonus, Output::new);

        /** Binning weight for a given chip quality. */
        public int weightFor(int quality) {
            return Math.max(0, weight + bonus * Math.max(0, quality) / 100);
        }
    }

    public static final MapCodec<ProcessingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            MachineType.CODEC.fieldOf("machine").forGetter(ProcessingRecipe::machine),
            Input.CODEC.listOf().fieldOf("inputs").forGetter(ProcessingRecipe::inputs),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("tool").forGetter(ProcessingRecipe::tool),
            Output.CODEC.listOf().fieldOf("outputs").forGetter(ProcessingRecipe::outputs),
            Codec.intRange(1, 72_000).optionalFieldOf("time", 100).forGetter(ProcessingRecipe::time),
            Codec.intRange(0, 1_000_000).optionalFieldOf("energy", 16).forGetter(ProcessingRecipe::energy),
            Codec.BOOL.optionalFieldOf("binning", false).forGetter(ProcessingRecipe::binning),
            Codec.BOOL.optionalFieldOf("stamp_quality", false).forGetter(ProcessingRecipe::stampQuality),
            Codec.BOOL.optionalFieldOf("carry_quality", false).forGetter(ProcessingRecipe::carryQuality)
    ).apply(i, ProcessingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipe> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ProcessingRecipe decode(RegistryFriendlyByteBuf buf) {
            MachineType m = MachineType.values()[buf.readVarInt()];
            List<Input> in = Input.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
            Optional<Ingredient> tool = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
            List<Output> out = Output.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
            return new ProcessingRecipe(m, in, tool, out, buf.readVarInt(), buf.readVarInt(), buf.readBoolean(),
                    buf.readBoolean(), buf.readBoolean());
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, ProcessingRecipe r) {
            buf.writeVarInt(r.machine.ordinal());
            Input.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, r.inputs);
            ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).encode(buf, r.tool);
            Output.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, r.outputs);
            buf.writeVarInt(r.time);
            buf.writeVarInt(r.energy);
            buf.writeBoolean(r.binning);
            buf.writeBoolean(r.stampQuality);
            buf.writeBoolean(r.carryQuality);
        }
    };

    /** Shapeless match with counts; each input slot serves one ingredient. */
    @Override
    public boolean matches(MachineInput input, Level level) {
        if (input.machine() != machine) return false;
        if (tool.isPresent() && !tool.get().test(input.tool())) return false;
        int[] a = assign(input.items());
        if (a == null) return false;
        // an item this recipe has no use for means the player is loading another one (amethyst on its way to a
        // DUV lens): don't start the smaller recipe that happens to fit (glass + silver plate = blank photomask)
        boolean[] used = new boolean[input.items().size()];
        for (int s : a) used[s] = true;
        for (int s = 0; s < used.length; s++) {
            ItemStack st = input.items().get(s);
            if (!used[s] && !st.isEmpty() && !accepts(st)) return false;
        }
        return true;
    }

    /** @return for every recipe input, the slot index that provides it, or null if the inputs are not there. */
    public int[] assign(List<ItemStack> slots) {
        int[] out = new int[inputs.size()];
        boolean[] used = new boolean[slots.size()];
        for (int k = 0; k < inputs.size(); k++) {
            Input in = inputs.get(k);
            int found = -1;
            for (int s = 0; s < slots.size(); s++) {
                ItemStack st = slots.get(s);
                if (!used[s] && st.getCount() >= in.count && in.ingredient.test(st)) {
                    found = s;
                    break;
                }
            }
            if (found < 0) return null;
            used[found] = true;
            out[k] = found;
        }
        return out;
    }

    /** True if the stack could be an ingredient of this recipe (used to route automated inserts). */
    public boolean accepts(ItemStack stack) {
        for (Input in : inputs) if (in.ingredient.test(stack)) return true;
        return false;
    }

    @Override
    public ItemStack assemble(MachineInput input, HolderLookup.Provider registries) {
        return getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0).item;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Input in : inputs) list.add(in.ingredient);
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PROCESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PROCESSING.get();
    }
}
