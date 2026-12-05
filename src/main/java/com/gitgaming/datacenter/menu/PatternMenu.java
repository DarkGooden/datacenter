package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.crafting.Pattern;
import com.gitgaming.datacenter.item.PatternItem;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.registry.ModMenus;
import com.gitgaming.datacenter.storage.FluidUnits;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Editing a Processing Pattern held in a hand. Every slot of the pattern is a "ghost" slot: clicking one with an
 * item copies it (left: the whole stack, right: one), with an empty hand clears it; the fluid slots take the fluid
 * of a bucket or tank. Amounts change with the mouse wheel ({@link #clickMenuButton}). Each change is written to
 * the pattern straight away.
 */
public class PatternMenu extends AbstractContainerMenu {
    public static final int IN = 0, FLUID = Pattern.MAX_INPUTS, OUT = FLUID + Pattern.MAX_FLUIDS,
            FLUID_OUT = OUT + Pattern.MAX_OUTPUTS, SIZE = FLUID_OUT + Pattern.MAX_FLUIDS;
    public static final int IN_X = 14, FLUID_X = 74, ARROW_X = 96, OUT_X = 122, FLUID_OUT_X = 142, TOP = 22, INV_Y = 84, HOTBAR_Y = 142;
    /** Button ops: slot * 4 + op. */
    public static final int OP_UP = 0, OP_DOWN = 1, OP_UP_BIG = 2, OP_DOWN_BIG = 3;

    private final InteractionHand hand;
    private final Player player;
    private final SimpleContainer ghost = new SimpleContainer(SIZE);
    private final ContainerData amounts;
    private final int lockedSlot;

    public PatternMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readEnum(InteractionHand.class));
    }

    public PatternMenu(int containerId, Inventory inventory, InteractionHand hand) {
        super(ModMenus.PATTERN.get(), containerId);
        this.hand = hand;
        this.player = inventory.player;
        this.amounts = new SimpleContainerData(Pattern.MAX_FLUIDS * 2);
        this.lockedSlot = hand == InteractionHand.MAIN_HAND ? inventory.selected : -1;
        addDataSlots(amounts);
        if (!player.level().isClientSide) load(player.getItemInHand(hand).get(ModComponents.PATTERN.get()));
        for (int i = 0; i < Pattern.MAX_INPUTS; i++) addSlot(new Ghost(IN + i, IN_X + (i % 3) * 18, TOP + (i / 3) * 18));
        for (int i = 0; i < Pattern.MAX_FLUIDS; i++) addSlot(new Ghost(FLUID + i, FLUID_X, TOP + i * 18));
        for (int i = 0; i < Pattern.MAX_OUTPUTS; i++) addSlot(new Ghost(OUT + i, OUT_X, TOP + i * 18));
        for (int i = 0; i < Pattern.MAX_FLUIDS; i++) addSlot(new Ghost(FLUID_OUT + i, FLUID_OUT_X, TOP + i * 18));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y) {
                @Override
                public boolean mayPickup(Player p) {
                    return getContainerSlot() != lockedSlot;
                }
            });
        }
    }

    private final class Ghost extends Slot {
        Ghost(int index, int x, int y) {
            super(ghost, index, x, y);
        }

        @Override
        public boolean mayPickup(Player p) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    private void load(Pattern p) {
        if (p == null) return;
        for (int i = 0; i < Math.min(p.inputs().size(), Pattern.MAX_INPUTS); i++) ghost.setItem(IN + i, p.inputs().get(i).copy());
        for (int i = 0; i < Math.min(p.fluids().size(), Pattern.MAX_FLUIDS); i++) {
            ghost.setItem(FLUID + i, FluidUnits.template(p.fluids().get(i)));
            amounts.set(i, p.fluids().get(i).getAmount());
        }
        for (int i = 0; i < Math.min(p.outputs().size(), Pattern.MAX_OUTPUTS); i++) ghost.setItem(OUT + i, p.outputs().get(i).copy());
        for (int i = 0; i < Math.min(p.fluidOutputs().size(), Pattern.MAX_FLUIDS); i++) {
            ghost.setItem(FLUID_OUT + i, FluidUnits.template(p.fluidOutputs().get(i)));
            amounts.set(Pattern.MAX_FLUIDS + i, p.fluidOutputs().get(i).getAmount());
        }
    }

    /** Writes the slots to the held pattern (server side). */
    private void save() {
        if (player.level().isClientSide) return;
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof PatternItem)) return;
        List<ItemStack> in = new ArrayList<>(), out = new ArrayList<>();
        List<FluidStack> fl = new ArrayList<>(), flOut = new ArrayList<>();
        for (int i = 0; i < Pattern.MAX_INPUTS; i++) if (!ghost.getItem(IN + i).isEmpty()) in.add(ghost.getItem(IN + i).copy());
        for (int i = 0; i < Pattern.MAX_FLUIDS; i++) {
            ItemStack t = ghost.getItem(FLUID + i);
            if (!t.isEmpty()) fl.add(FluidUnits.fluid(t, Math.max(1, amounts.get(i))));
        }
        for (int i = 0; i < Pattern.MAX_OUTPUTS; i++) if (!ghost.getItem(OUT + i).isEmpty()) out.add(ghost.getItem(OUT + i).copy());
        for (int i = 0; i < Pattern.MAX_FLUIDS; i++) {
            ItemStack t = ghost.getItem(FLUID_OUT + i);
            if (!t.isEmpty()) flOut.add(FluidUnits.fluid(t, Math.max(1, amounts.get(Pattern.MAX_FLUIDS + i))));
        }
        if (in.isEmpty() && fl.isEmpty() && out.isEmpty() && flOut.isEmpty()) held.remove(ModComponents.PATTERN.get());
        else held.set(ModComponents.PATTERN.get(), new Pattern(in, fl, out, flOut));
    }

    public int fluidAmount(int i) {
        return amounts.get(i);
    }

    public static boolean isFluidSlot(int slot) {
        return (slot >= FLUID && slot < OUT) || (slot >= FLUID_OUT && slot < SIZE);
    }

    /** The amounts index of a fluid slot (inputs 0-2, outputs 3-5). */
    public static int amountIndex(int slot) {
        return slot < OUT ? slot - FLUID : Pattern.MAX_FLUIDS + slot - FLUID_OUT;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player p) {
        if (slotId >= 0 && slotId < SIZE) {
            if (clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) setGhost(slotId, getCarried(), button == 1);
            return;
        }
        if (clickType == ClickType.SWAP && button == lockedSlot) return;
        super.clicked(slotId, button, clickType, p);
    }

    private void setGhost(int slot, ItemStack carried, boolean one) {
        if (isFluidSlot(slot)) {
            int i = amountIndex(slot);
            FluidStack f = carried.isEmpty() ? FluidStack.EMPTY : FluidUtil.getFluidContained(carried).orElse(FluidStack.EMPTY);
            if (carried.isEmpty() || !f.isEmpty()) {
                ghost.setItem(slot, f.isEmpty() ? ItemStack.EMPTY : FluidUnits.template(f));
                amounts.set(i, f.isEmpty() ? 0 : Math.min(f.getAmount(), Pattern.MAX_FLUID_MB));
            }
        } else {
            ghost.setItem(slot, carried.isEmpty() ? ItemStack.EMPTY
                    : carried.copyWithCount(one ? 1 : Math.min(carried.getCount(), carried.getMaxStackSize())));
        }
        save();
    }

    @Override
    public boolean clickMenuButton(Player p, int id) {
        int slot = id / 4, op = id % 4;
        if (slot < 0 || slot >= SIZE || ghost.getItem(slot).isEmpty()) return false;
        boolean up = op == OP_UP || op == OP_UP_BIG, big = op == OP_UP_BIG || op == OP_DOWN_BIG;
        if (isFluidSlot(slot)) {
            int i = amountIndex(slot), step = big ? 1000 : 100;
            amounts.set(i, Mth.clamp(amounts.get(i) + (up ? step : -step), 1, Pattern.MAX_FLUID_MB));
        } else {
            ItemStack s = ghost.getItem(slot);
            int step = big ? 16 : 1;
            s.setCount(Mth.clamp(s.getCount() + (up ? step : -step), 1, s.getMaxStackSize()));
            ghost.setItem(slot, s);
        }
        save();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        return p.getItemInHand(hand).getItem() instanceof PatternItem;
    }
}
