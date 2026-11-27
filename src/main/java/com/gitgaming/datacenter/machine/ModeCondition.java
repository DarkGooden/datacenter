package com.gitgaming.datacenter.machine;

import com.gitgaming.datacenter.Config;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.conditions.ICondition;

/** Recipe condition {@code {"type": "datacenter:mode", "mode": "simple"}}: true when the config's recipe mode matches. */
public record ModeCondition(Config.RecipeMode mode) implements ICondition {
    public static final MapCodec<ModeCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Config.RecipeMode.CODEC.fieldOf("mode").forGetter(ModeCondition::mode)
    ).apply(i, ModeCondition::new));

    @Override
    public boolean test(IContext context) {
        return Config.recipeMode() == mode;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
