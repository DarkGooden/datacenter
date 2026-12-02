package com.gitgaming.datacenter.cloud;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.menu.TerminalHost;
import com.gitgaming.datacenter.menu.TerminalMenu;
import com.gitgaming.datacenter.security.NetworkSecurity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A Storage Terminal in the hand. Use it on a Cloud Gateway to link it to that network, then use it anywhere:
 * within {@code wireless.range} blocks of the gateway it works like a terminal (a small FE cost per action);
 * farther away, or in another dimension, it goes through the cloud with the Cloud Terminal's latency and cost
 * (if {@code wireless.throughCloud} allows it).
 */
public class WirelessTerminalItem extends Item {
    public WirelessTerminalItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public record Link(ResourceKey<Level> dim, BlockPos pos) {}

    /** Where the item is linked, or null. */
    @Nullable
    public static Link link(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ResourceLocation dim = ResourceLocation.tryParse(tag.getString("dim"));
        if (!tag.contains("dim") || dim == null) return null;
        return new Link(ResourceKey.create(Registries.DIMENSION, dim), new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof CloudGatewayBlockEntity)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            CompoundTag tag = new CompoundTag();
            tag.putString("dim", level.dimension().location().toString());
            tag.putInt("x", pos.getX());
            tag.putInt("y", pos.getY());
            tag.putInt("z", pos.getZ());
            ctx.getItemInHand().set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            if (ctx.getPlayer() != null) ctx.getPlayer().displayClientMessage(Component.translatable("message.datacenter.wireless.linked",
                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);
        Link link = link(stack);
        if (link == null) {
            sp.displayClientMessage(Component.translatable("message.datacenter.wireless.unlinked").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        Host host = new Host(sp, link);
        Component problem = host.problem();
        if (problem != null) {
            sp.displayClientMessage(problem.copy().withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new TerminalMenu(id, inv, host, link.pos()),
                Component.translatable("item.datacenter.wireless_terminal")), buf -> buf.writeBlockPos(link.pos()));
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Link link = link(stack);
        if (link == null) {
            tooltip.add(Component.translatable("tooltip.datacenter.wireless.unlinked").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.datacenter.wireless.linked", link.dim().location().toString(),
                    link.pos().getX(), link.pos().getY(), link.pos().getZ()).withStyle(ChatFormatting.AQUA));
        }
        int range;
        try {
            range = Config.WIRELESS_RANGE.get();
        } catch (IllegalStateException e) {
            range = 64;
        }
        tooltip.add(Component.translatable("tooltip.datacenter.wireless.range", range).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** The terminal menu's view of a Wireless Terminal carried by a player. */
    static final class Host implements TerminalHost {
        private final ServerPlayer player;
        private final Link link;

        Host(ServerPlayer player, Link link) {
            this.player = player;
            this.link = link;
        }

        @Nullable
        private CloudGatewayBlockEntity gateway() {
            ServerLevel sl = player.server.getLevel(link.dim());
            if (sl == null || !sl.isLoaded(link.pos())) return null;
            return sl.getBlockEntity(link.pos()) instanceof CloudGatewayBlockEntity g ? g : null;
        }

        private boolean inRange() {
            long r = Config.WIRELESS_RANGE.get();
            return player.level().dimension().equals(link.dim()) && player.blockPosition().distSqr(link.pos()) <= (double) (r * r);
        }

        private boolean reachable() {
            return inRange() || Config.WIRELESS_CLOUD.get();
        }

        /** Why the terminal cannot open right now, or null. */
        @Nullable
        Component problem() {
            if (!reachable()) return Component.translatable("message.datacenter.wireless.out_of_range", Config.WIRELESS_RANGE.get());
            CloudGatewayBlockEntity g = gateway();
            ControllerBlockEntity c = g == null ? null : g.getOnlineController();
            if (c == null) return Component.translatable("message.datacenter.terminal_offline");
            if (!NetworkSecurity.allowed(player, c)) {
                return Component.translatable("message.datacenter.security.denied", c.getAccess().ownerName());
            }
            return null;
        }

        @Nullable
        @Override
        public ControllerBlockEntity getOnlineController() {
            if (!reachable()) return null;
            CloudGatewayBlockEntity g = gateway();
            return g == null ? null : g.getOnlineController();
        }

        @Override
        public int lunMask() {
            CloudGatewayBlockEntity g = gateway();
            return g == null ? 0 : g.lunMask();
        }

        @Override
        public int latency() {
            if (inRange()) return 0;
            return player.level().dimension().equals(link.dim()) ? Config.CLOUD_LATENCY.get() : Config.CLOUD_DIMENSION_LATENCY.get();
        }

        @Override
        public long actionCost() {
            return inRange() ? Config.WIRELESS_OPERATION_COST.get() : Config.CLOUD_OPERATION_COST.get();
        }

        @Override
        public boolean stillValid(Player p) {
            if (p != player || !player.isAlive()) return false;
            boolean carried = false;
            for (ItemStack s : player.getInventory().items) carried |= s.getItem() instanceof WirelessTerminalItem && link.equals(link(s));
            for (ItemStack s : player.getInventory().offhand) carried |= s.getItem() instanceof WirelessTerminalItem && link.equals(link(s));
            if (!carried) return false;
            ControllerBlockEntity c = getOnlineController();
            return c == null || NetworkSecurity.allowed(player, c);
        }
    }
}
