package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Controller of the cooling tower multiblock (see {@link CoolingTowerBlockEntity}). */
public class CoolingTowerBlock extends PowerDeviceBlock {
    public static final MapCodec<CoolingTowerBlock> CODEC = simpleCodec(CoolingTowerBlock::new);

    public CoolingTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoolingTowerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.COOLING_TOWER.get(), CoolingTowerBlockEntity::serverTick);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.machine.cooling_tower").withStyle(s -> s.withColor(0x8D9AA8)));
        tooltip.add(Component.translatable("tooltip.datacenter.multiblock", 3, 5, 3).withStyle(s -> s.withColor(0x2FD4FF)));
    }
}
