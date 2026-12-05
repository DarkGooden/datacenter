package com.gitgaming.datacenter.crypto;

import com.gitgaming.datacenter.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Wallet: holds DataCoin as a balance. The first player to use it owns it; use it again to see the balance. */
public class WalletItem extends Item {
    public WalletItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static Wallet wallet(ItemStack stack) {
        return stack.getOrDefault(ModComponents.WALLET.get(), Wallet.EMPTY);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Wallet w = wallet(stack);
            if (!w.bound()) {
                stack.set(ModComponents.WALLET.get(), w.boundTo(player));
                player.displayClientMessage(Component.translatable("message.datacenter.wallet.bound").withStyle(ChatFormatting.GOLD), true);
            } else {
                player.displayClientMessage(Component.translatable("message.datacenter.wallet.balance", w.ownerName(), Wallet.fmt(w.balance()))
                        .withStyle(ChatFormatting.GOLD), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Wallet w = wallet(stack);
        tooltip.add(w.bound() ? Component.translatable("tooltip.datacenter.wallet.owner", w.ownerName()).withStyle(ChatFormatting.GRAY)
                : Component.translatable("tooltip.datacenter.wallet.unbound").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.wallet.balance", Wallet.fmt(w.balance())).withStyle(ChatFormatting.GOLD));
    }
}
