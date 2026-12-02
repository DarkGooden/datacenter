package com.gitgaming.datacenter.cloud;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A Storage Terminal that reaches its network through a paired Cloud Gateway instead of fibre: it works anywhere,
 * in any dimension, as long as the gateway's network is loaded. Every action waits for the round trip
 * ({@code cloudLatency}, longer across dimensions) and costs the network {@code cloudOperationCost} FE.
 */
public class CloudTerminalBlockEntity extends TerminalBlockEntity {
    @Nullable
    private ResourceKey<Level> gatewayDim;
    @Nullable
    private BlockPos gatewayPos;

    public CloudTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLOUD_TERMINAL.get(), pos, state);
    }

    public void pair(ResourceKey<Level> dim, BlockPos pos) {
        gatewayDim = dim;
        gatewayPos = pos.immutable();
        setChanged();
    }

    public boolean isPaired() {
        return gatewayPos != null && gatewayDim != null;
    }

    /** A fibre network next to a cloud terminal does not own it: it always goes through its gateway. */
    @Override
    public void link(BlockPos controller, long now) {
    }

    @Nullable
    public CloudGatewayBlockEntity gateway() {
        if (level == null || level.getServer() == null || !isPaired()) return null;
        ServerLevel sl = level.getServer().getLevel(gatewayDim);
        if (sl == null || !sl.isLoaded(gatewayPos)) return null;
        return sl.getBlockEntity(gatewayPos) instanceof CloudGatewayBlockEntity g ? g : null;
    }

    @Nullable
    @Override
    public ControllerBlockEntity getOnlineController() {
        CloudGatewayBlockEntity g = gateway();
        return g == null ? null : g.getOnlineController();
    }

    @Override
    public int lunMask() {
        CloudGatewayBlockEntity g = gateway();
        return g == null ? 0 : g.lunMask();
    }

    @Override
    public void setLunMask(int mask) {
    }

    public boolean crossDimension() {
        return level != null && gatewayDim != null && !level.dimension().equals(gatewayDim);
    }

    @Override
    public long actionCost() {
        return Config.CLOUD_OPERATION_COST.get();
    }

    /** Ticks every action waits for its round trip. */
    @Override
    public int latency() {
        return crossDimension() ? Config.CLOUD_DIMENSION_LATENCY.get() : Config.CLOUD_LATENCY.get();
    }

    public Component describe() {
        if (!isPaired()) return Component.translatable("message.datacenter.cloud.unpaired");
        return Component.translatable("message.datacenter.cloud.paired", gatewayDim.location().toString(),
                gatewayPos.getX(), gatewayPos.getY(), gatewayPos.getZ(), latency() * 50);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (isPaired()) {
            tag.putString("gatewayDim", gatewayDim.location().toString());
            tag.put("gatewayPos", NbtUtils.writeBlockPos(gatewayPos));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation dim = ResourceLocation.tryParse(tag.getString("gatewayDim"));
        gatewayDim = dim == null || tag.getString("gatewayDim").isEmpty() ? null : ResourceKey.create(Registries.DIMENSION, dim);
        gatewayPos = NbtUtils.readBlockPos(tag, "gatewayPos").orElse(null);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.cloud_terminal");
    }
}
