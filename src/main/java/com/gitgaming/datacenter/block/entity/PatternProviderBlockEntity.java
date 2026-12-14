package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.block.PatternProviderBlock;
import com.gitgaming.datacenter.crafting.Pattern;
import com.gitgaming.datacenter.item.PatternItem;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Pattern Provider: holds up to 9 Processing Patterns and lets autocrafting run them in the machine it faces,
 * sending items and fluids in through the machine's capabilities and taking the outputs back.
 */
public class PatternProviderBlockEntity extends TerminalBlockEntity {
    public static final int SLOTS = 9;

    private final SimpleContainer patterns = new SimpleContainer(SLOTS) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof PatternItem;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean stillValid(Player player) {
            return PatternProviderBlockEntity.this.stillValid(player);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            PatternProviderBlockEntity.this.setChanged();
        }
    };

    public PatternProviderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PATTERN_PROVIDER.get(), pos, state);
    }

    public SimpleContainer container() {
        return patterns;
    }

    /** The valid patterns it holds. */
    public List<Pattern> patterns() {
        List<Pattern> list = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) {
            Pattern p = PatternItem.pattern(patterns.getItem(i));
            if (p != null) list.add(p);
        }
        return list;
    }

    @Nullable
    public Pattern find(ResourceLocation id) {
        for (Pattern p : patterns()) if (p.id().equals(id)) return p;
        return null;
    }

    private Direction facing() {
        return getBlockState().getValue(PatternProviderBlock.FACING);
    }

    public BlockPos machinePos() {
        return worldPosition.relative(facing());
    }

    @Nullable
    public IItemHandler machineItems() {
        if (level == null) return null;
        if (level.getBlockEntity(machinePos()) instanceof com.gitgaming.datacenter.machine.MachineBlockEntity mb) return mb.automation;
        // a vanilla furnace only takes fuel from the side: use its whole inventory (input, fuel, result) instead
        Direction side = level.getBlockEntity(machinePos()) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
                ? null : facing().getOpposite();
        return level.getCapability(Capabilities.ItemHandler.BLOCK, machinePos(), side);
    }

    @Nullable
    public IFluidHandler machineFluids() {
        if (level == null) return null;
        return level.getCapability(Capabilities.FluidHandler.BLOCK, machinePos(), facing().getOpposite());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, patterns.getItems(), registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        patterns.getItems().clear();
        ContainerHelper.loadAllItems(tag, patterns.getItems(), registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.pattern_provider");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new DispenserMenu(containerId, inventory, patterns);
    }
}
