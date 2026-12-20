package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.billing.ContractTier;
import com.gitgaming.datacenter.block.ExascaleMainframeBlock;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Exascale Mainframe: a network block that is the end goal of a datacenter. It is online while its network is online
 * and has the CPU cores the customer contracts reserve plus {@code mainframeCores}. Every second it counts a streak:
 * the mainframe online, at least {@code mainframeContracts} Enterprise contracts running on the network's Billing
 * Consoles and the service up (see {@link ControllerBlockEntity#serviceUp}). One second down resets the streak. A streak
 * of {@code mainframeSeconds} (a Minecraft day) is five nines for real: the players nearby get the
 * {@code datacenter:five_nines_day} advancement. Bringing it online gives {@code datacenter:exascale}.
 */
public class ExascaleMainframeBlockEntity extends TerminalBlockEntity {
    /** Players within this distance get the advancements. */
    private static final double AWARD_RANGE = 128;

    private int streak;
    private int best;
    private boolean reached;

    public ExascaleMainframeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXASCALE_MAINFRAME.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ExascaleMainframeBlockEntity m) {
        if (level.getGameTime() % 20 == 0) m.second(level, state);
    }

    private int coresNeeded(ControllerBlockEntity c) {
        return c.contractCores() + Config.MAINFRAME_CORES.get();
    }

    private boolean online(ControllerBlockEntity c) {
        return c != null && c.cores() >= coresNeeded(c);
    }

    private void second(Level level, BlockState state) {
        ControllerBlockEntity c = getOnlineController();
        boolean online = online(c);
        if (state.getValue(ExascaleMainframeBlock.ONLINE) != online) {
            level.setBlock(worldPosition, state.setValue(ExascaleMainframeBlock.ONLINE, online), 3);
            if (online) {
                award(level, "exascale");
                ModSounds.play(level, worldPosition, ModSounds.TASK_DONE, 0.6f);
            }
        }
        boolean counting = online && c.serviceUp() && c.runningContracts(ContractTier.ENTERPRISE) >= Config.MAINFRAME_CONTRACTS.get();
        streak = counting ? streak + 1 : 0;
        best = Math.max(best, streak);
        if (streak >= Config.MAINFRAME_SECONDS.get()) {
            award(level, "five_nines_day");
            if (!reached) {
                reached = true;
                ModSounds.play(level, worldPosition, ModSounds.TASK_DONE, 1.0f);
            }
        }
        setChanged();
    }

    private void award(Level level, String name) {
        if (!(level instanceof ServerLevel sl)) return;
        AdvancementHolder adv = sl.getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Datacenter.MODID, name));
        if (adv == null) return;
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) > AWARD_RANGE * AWARD_RANGE) continue;
            for (String criterion : adv.value().criteria().keySet()) p.getAdvancements().award(adv, criterion);
        }
    }

    /** What a player sees when using the mainframe. */
    public Component status() {
        ControllerBlockEntity c = getOnlineController();
        int need = Config.MAINFRAME_SECONDS.get();
        Component state = c == null ? Component.translatable("message.datacenter.mainframe.no_network").withStyle(ChatFormatting.RED)
                : online(c) ? Component.translatable("message.datacenter.mainframe.online").withStyle(ChatFormatting.GREEN)
                : Component.translatable("message.datacenter.mainframe.offline").withStyle(ChatFormatting.GOLD);
        int cores = c == null ? 0 : (int) Math.floor(c.cores());
        int coresNeed = c == null ? Config.MAINFRAME_CORES.get() : coresNeeded(c);
        int enterprise = c == null ? 0 : c.runningContracts(ContractTier.ENTERPRISE);
        return Component.translatable("message.datacenter.mainframe.status", state, cores, coresNeed, enterprise,
                Config.MAINFRAME_CONTRACTS.get(), clock(Math.min(streak, need)), clock(need), clock(best));
    }

    private static String clock(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("streak", streak);
        tag.putInt("best", best);
        tag.putBoolean("reached", reached);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        streak = tag.getInt("streak");
        best = tag.getInt("best");
        reached = tag.getBoolean("reached");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.exascale_mainframe");
    }
}
