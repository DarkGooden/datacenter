package com.gitgaming.datacenter.compat.jade;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.IoBusBlockEntity;
import com.gitgaming.datacenter.block.entity.LevelEmitterBlockEntity;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.item.DriveItem;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

import java.util.Locale;

/**
 * Jade overlay: what you see when looking at a network block. The server fills a {@code datacenter} compound
 * (the client does not know the network state); the client turns it into lines. Loaded by Jade only.
 */
@WailaPlugin
public class DatacenterJadePlugin implements IWailaPlugin {
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Datacenter.MODID, "network");
    private static final String KEY = "datacenter";

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Class<? extends BlockEntity> type : java.util.List.of(ControllerBlockEntity.class, TerminalBlockEntity.class,
                IoBusBlockEntity.class, ServerRackBlockEntity.class, StorageArrayBlockEntity.class)) {
            registration.registerBlockDataProvider(Provider.INSTANCE, type);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Provider.INSTANCE, Block.class);
    }

    enum Provider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        // ------------------------------------------------------------ server

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            CompoundTag t = new CompoundTag();
            BlockEntity be = accessor.getBlockEntity();
            if (be instanceof ControllerBlockEntity c) {
                t.putBoolean("online", c.isOnline());
                if (c.getAccess().owner() != null) t.putString("owner", c.getAccess().ownerName());
                t.putInt("jobs", c.getJobs().size());
                t.putInt("cpu", (int) Math.round(c.cpuLoad() * 100));
                t.putDouble("cores", c.cores());
            } else if (be instanceof TerminalBlockEntity term) {
                t.putBoolean("online", term.getOnlineController() != null);
                t.putInt("luns", Integer.bitCount(term.lunMask()));
                if (term instanceof LevelEmitterBlockEntity e) t.putLong("count", e.count());
                if (term instanceof com.gitgaming.datacenter.menu.FilterDevice d && !d.filterSettings().redstoneAllows(accessor.getLevel(), accessor.getPosition())) {
                    t.putBoolean("paused", true);
                }
                if (term instanceof com.gitgaming.datacenter.block.entity.StockKeeperBlockEntity
                        || term instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity
                        || term instanceof com.gitgaming.datacenter.block.entity.PatternProviderBlockEntity
                        || term instanceof com.gitgaming.datacenter.crypto.CryptoConsoleBlockEntity) t.remove("luns");
                if (term instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity b) t.putInt("contracts", b.activeContracts());
                ControllerBlockEntity net = term.getOnlineController();
                if (term instanceof com.gitgaming.datacenter.crypto.CryptoConsoleBlockEntity && net != null) {
                    t.putLong("dc", net.cryptoBalance());
                    t.putInt("share", net.miningShare());
                    t.putDouble("hash", net.hashrate());
                }
            } else if (be instanceof IoBusBlockEntity bus) {
                t.putBoolean("online", bus.isOnline());
                t.putInt("luns", Integer.bitCount(bus.lunMask()));
                if (!bus.filterSettings().redstoneAllows(accessor.getLevel(), accessor.getPosition())) t.putBoolean("paused", true);
            } else if (be instanceof ServerRackBlockEntity rack) {
                t.putString("rack", rack.getStatus().name());
                t.putDouble("temp", rack.getTemperature());
            } else if (be instanceof StorageArrayBlockEntity array) {
                t.putString("array", array.getStatus().name());
                t.putString("raid", array.getRaidLevel().label());
                t.putInt("missing", array.getData().get(StorageArrayBlockEntity.D_MISSING));
                t.putInt("rebuild", array.getData().get(StorageArrayBlockEntity.D_REBUILD));
                t.putDouble("temp", array.getTemperature());
            } else {
                return;
            }
            data.put(KEY, t);
        }

        // ------------------------------------------------------------ client

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag t = accessor.getServerData().getCompound(KEY);
            if (t.isEmpty()) return;
            if (t.contains("online")) {
                tooltip.add(t.getBoolean("online")
                        ? Component.translatable("gui.datacenter.status.online").withStyle(ChatFormatting.GREEN)
                        : Component.translatable("gui.datacenter.status.offline").withStyle(ChatFormatting.RED));
            }
            if (t.contains("owner")) tooltip.add(Component.translatable("jade.datacenter.owner", t.getString("owner")));
            if (t.contains("cpu")) {
                tooltip.add(Component.translatable("jade.datacenter.cpu", t.getInt("cpu"), fmt(t.getDouble("cores"))));
                if (t.getInt("jobs") > 0) tooltip.add(Component.translatable("jade.datacenter.jobs", t.getInt("jobs")));
            }
            if (t.contains("luns")) tooltip.add(Component.translatable("jade.datacenter.luns", t.getInt("luns")));
            if (t.contains("contracts")) tooltip.add(Component.translatable("jade.datacenter.contracts", t.getInt("contracts")));
            if (t.contains("dc")) {
                tooltip.add(Component.translatable("jade.datacenter.balance", com.gitgaming.datacenter.crypto.Wallet.fmt(t.getLong("dc")))
                        .withStyle(ChatFormatting.GOLD));
                if (t.getInt("share") > 0) {
                    tooltip.add(Component.translatable("jade.datacenter.mining", t.getInt("share") * 25,
                            String.format(Locale.ROOT, "%.2f", t.getDouble("hash"))).withStyle(ChatFormatting.AQUA));
                }
            }
            if (t.contains("count")) tooltip.add(Component.translatable("gui.datacenter.emitter.now", DriveItem.fmt(t.getLong("count"))));
            if (t.getBoolean("paused")) tooltip.add(Component.translatable("jade.datacenter.paused").withStyle(ChatFormatting.GOLD));
            if (t.contains("rack")) {
                String st = t.getString("rack");
                tooltip.add(Component.translatable("gui.datacenter.status." + st.toLowerCase(Locale.ROOT)).withStyle(color(st)));
            }
            if (t.contains("array")) {
                String st = t.getString("array");
                Component status = switch (st) {
                    case "REBUILDING" -> Component.translatable("gui.datacenter.array.status.rebuilding", t.getInt("rebuild"));
                    case "DEGRADED" -> Component.translatable("gui.datacenter.array.status.degraded", t.getInt("missing"));
                    default -> Component.translatable("gui.datacenter.array.status." + st.toLowerCase(Locale.ROOT));
                };
                tooltip.add(Component.literal(t.getString("raid") + " · ").append(status.copy().withStyle(color(st))));
            }
            if (t.contains("temp")) tooltip.add(Component.translatable("jade.datacenter.temperature", fmt(t.getDouble("temp"))));
        }

        private static ChatFormatting color(String status) {
            return switch (status) {
                case "ONLINE", "OPTIMAL" -> ChatFormatting.GREEN;
                case "THROTTLED", "DEGRADED", "REBUILDING", "NO_ARRAY" -> ChatFormatting.GOLD;
                case "OFFLINE" -> ChatFormatting.GRAY;
                default -> ChatFormatting.RED;
            };
        }

        private static String fmt(double v) {
            return String.format(Locale.ROOT, "%.1f", v);
        }
    }
}
