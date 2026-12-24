package com.gitgaming.datacenter.billing;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Locale;

/** A customer contract: put it in a Billing Console on the network and it pays every cycle the SLA is met. */
public class ContractItem extends Item {
    private final ContractTier tier;

    public ContractItem(ContractTier tier, Properties properties) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public ContractTier tier() {
        return tier;
    }

    public static ContractState state(ItemStack stack) {
        ContractState s = stack.get(ModComponents.CONTRACT.get());
        return s == null ? ContractState.NEW : s;
    }

    static String pct(double v) {
        return String.format(Locale.ROOT, "%.1f", v).replaceAll("[.]0$", "");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ContractState s = state(stack);
        Component terms = tier.storage() > 0
                ? Component.translatable("tooltip.datacenter.contract.terms_storage", com.gitgaming.datacenter.item.DriveItem.fmt(tier.storage()), pct(tier.sla()))
                : tier.spikeCores() > 0
                ? Component.translatable("tooltip.datacenter.contract.terms_burst", tier.cores(), tier.cores() + tier.spikeCores(), pct(tier.sla()))
                : Component.translatable("tooltip.datacenter.contract.terms", tier.cores(), pct(tier.sla()));
        tooltip.add(terms.copy().withStyle(ChatFormatting.GRAY));
        if (s.spike() > 0 && !s.cancelled()) {
            tooltip.add(Component.translatable("tooltip.datacenter.contract.spike", s.spike()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.add(Component.translatable("tooltip.datacenter.contract.pay", tier.pay(), Config.contractCurrency().getDescription(),
                Config.CONTRACT_CYCLE.get() / 60).withStyle(ChatFormatting.GRAY));
        if (s.held() && !s.cancelled()) {
            tooltip.add(Component.translatable("tooltip.datacenter.contract.held").withStyle(ChatFormatting.GOLD));
        } else if (s.cancelled()) {
            tooltip.add(Component.translatable("tooltip.datacenter.contract.cancelled").withStyle(ChatFormatting.RED));
        } else if (s.seconds() > 0 || s.last() >= 0 || s.billed() > 0) {
            int cycle = Math.max(1, Config.CONTRACT_CYCLE.get());
            tooltip.add(Component.translatable("tooltip.datacenter.contract.cycle", 100 * s.seconds() / cycle, pct(s.uptime()))
                    .withStyle(s.uptime() >= tier.sla() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.datacenter.contract.idle").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (s.last() >= 0) {
            boolean met = s.last() / 10.0 >= tier.sla();
            tooltip.add(Component.translatable(met ? "tooltip.datacenter.contract.last_met" : "tooltip.datacenter.contract.last_missed",
                    pct(s.last() / 10.0)).withStyle(met ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        if (s.billed() > 0 || s.owed() > 0) {
            tooltip.add(Component.translatable("tooltip.datacenter.contract.billed", s.billed(), s.owed()).withStyle(ChatFormatting.AQUA));
        }
        if (s.breaches() > 0) {
            tooltip.add(Component.translatable("tooltip.datacenter.contract.breaches", s.breaches(), Config.CONTRACT_BREACHES.get())
                    .withStyle(ChatFormatting.RED));
        }
    }
}
