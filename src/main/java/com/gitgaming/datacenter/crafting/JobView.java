package com.gitgaming.datacenter.crafting;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** What a terminal shows of one queued autocrafting job. */
public record JobView(ItemStack target, long amount, int progress, boolean waiting) {
    public static final StreamCodec<RegistryFriendlyByteBuf, JobView> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, JobView::target,
            ByteBufCodecs.VAR_LONG, JobView::amount,
            ByteBufCodecs.VAR_INT, JobView::progress,
            ByteBufCodecs.BOOL, JobView::waiting,
            JobView::new);

    public static JobView of(CraftJob job) {
        return new JobView(job.target(), job.amount(), job.progressPercent(), job.isWaiting());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JobView v && v.amount == amount && v.progress == progress && v.waiting == waiting
                && ItemStack.isSameItemSameComponents(v.target, target);
    }

    @Override
    public int hashCode() {
        return ((ItemStack.hashItemAndComponents(target) * 31 + Long.hashCode(amount)) * 31 + progress) * 2 + (waiting ? 1 : 0);
    }
}
