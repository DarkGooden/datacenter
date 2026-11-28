package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Immersion cooling tank (see {@link ImmersionTankBlockEntity}). Use a Dielectric Coolant bottle on it to fill it. */
public class ImmersionTankBlock extends PowerDeviceBlock {
    public static final MapCodec<ImmersionTankBlock> CODEC = simpleCodec(ImmersionTankBlock::new);

    public ImmersionTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ImmersionTankBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.IMMERSION_TANK.get(), ImmersionTankBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (ImmersionTankBlockEntity.isCoolant(stack) && level.getBlockEntity(pos) instanceof ImmersionTankBlockEntity tank) {
            if (!level.isClientSide) {
                int before = stack.getCount();
                tank.pour(stack);
                if (stack.getCount() < before && !player.getAbilities().instabuild) {
                    player.getInventory().placeItemBackInInventory(ImmersionTankBlockEntity.emptyBottle());
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
}
