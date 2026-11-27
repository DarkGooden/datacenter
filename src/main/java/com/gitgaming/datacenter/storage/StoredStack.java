package com.gitgaming.datacenter.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** One item type held in storage: a count-1 template plus how many of it are stored. */
public record StoredStack(ItemStack template, long count) {
    public static final Codec<StoredStack> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.SINGLE_ITEM_CODEC.fieldOf("item").forGetter(StoredStack::template),
            Codec.LONG.fieldOf("count").forGetter(StoredStack::count)
    ).apply(i, StoredStack::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoredStack> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, StoredStack::template,
            ByteBufCodecs.VAR_LONG, StoredStack::count,
            StoredStack::new);

    public boolean matches(ItemStack other) {
        return ItemStack.isSameItemSameComponents(template, other);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof StoredStack s && s.count == count && ItemStack.isSameItemSameComponents(template, s.template);
    }

    @Override
    public int hashCode() {
        return 31 * ItemStack.hashItemAndComponents(template) + Long.hashCode(count);
    }
}
