package com.gitgaming.datacenter.crypto;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.registry.ModMenus;
import com.gitgaming.datacenter.registry.ModSounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Crypto Console screen: slot 0 holds a wallet, slots 1-9 show the shop's offers (click one to buy it), then the
 * player's inventory. Numbers reach the client as 16-bit data slots, so longs are split over four.
 */
public class CryptoMenu extends AbstractContainerMenu {
    public static final int WALLET = 0, OFFER = 1, PLAYER = OFFER + CryptoOps.MAX_OFFERS;
    public static final int WALLET_X = 8, WALLET_Y = 98, OFFER_Y = 132, INV_Y = 168, HOTBAR_Y = 226;
    // data slots
    public static final int D_SHARE = 0, D_ONLINE = 1, D_BALANCE = 2, D_HASH = 6, D_REWARD = 10, D_PRICE = 14, D_PREV = 18,
            D_HALVINGS = 22, D_OFFERS = 23, D_CLOUD = D_OFFERS + CryptoOps.MAX_OFFERS, D_SIZE = D_CLOUD + 1;
    // buttons
    public static final int B_SHARE_DOWN = 0, B_SHARE_UP = 1, B_TAKE_1 = 2, B_TAKE_10 = 3, B_DEPOSIT = 4, B_SELL_1 = 5,
            B_SELL_10 = 6, B_BUY_1 = 7, B_BUY_10 = 8, B_TO_WALLET = 9, B_FROM_WALLET = 10, B_CLOUD = 11;

    @Nullable
    private final CryptoConsoleBlockEntity console;
    private final Container wallet;
    private final SimpleContainer offers = new SimpleContainer(CryptoOps.MAX_OFFERS);
    private final ContainerData data;

    public CryptoMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, new SimpleContainer(1), new SimpleContainerData(D_SIZE));
    }

    public CryptoMenu(int containerId, Inventory inventory, CryptoConsoleBlockEntity console) {
        this(containerId, inventory, console, console.wallet(), new ServerData(console));
    }

    private CryptoMenu(int containerId, Inventory inventory, @Nullable CryptoConsoleBlockEntity console, Container wallet, ContainerData data) {
        super(ModMenus.CRYPTO.get(), containerId);
        this.console = console;
        this.wallet = wallet;
        this.data = data;
        addDataSlots(data);
        addSlot(new Slot(wallet, 0, WALLET_X, WALLET_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof WalletItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        if (console != null) {
            List<CryptoOps.Offer> list = CryptoOps.offers();
            for (int i = 0; i < list.size(); i++) offers.setItem(i, new ItemStack(list.get(i).item()));
        }
        for (int i = 0; i < CryptoOps.MAX_OFFERS; i++) {
            addSlot(new Slot(offers, i, 8 + i * 18, OFFER_Y) {
                @Override
                public boolean mayPickup(Player p) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
    }

    /** Server-side numbers, read live from the network and the market. */
    private static final class ServerData implements ContainerData {
        private final CryptoConsoleBlockEntity console;

        ServerData(CryptoConsoleBlockEntity console) {
            this.console = console;
        }

        private final int[] values = new int[D_SIZE];
        private long tick = Long.MIN_VALUE;

        @Override
        public int get(int i) {
            long now = console.getLevel() == null ? 0 : console.getLevel().getGameTime();
            if (now != tick) {
                tick = now;
                ControllerBlockEntity c = console.getOnlineController();
                CryptoMarket m = console.getLevel() instanceof ServerLevel sl ? CryptoMarket.get(sl) : null;
                List<CryptoOps.Offer> list = CryptoOps.offers();
                for (int k = 0; k < D_SIZE; k++) values[k] = compute(k, c, m, list);
            }
            return values[i];
        }

        private static int compute(int i, @Nullable ControllerBlockEntity c, @Nullable CryptoMarket m, List<CryptoOps.Offer> list) {
            if (i >= D_OFFERS && i < D_CLOUD) {
                int k = i - D_OFFERS;
                return k < list.size() ? Math.min(0xFFFF, list.get(k).price()) : 0;
            }
            if (i >= D_BALANCE && i < D_HALVINGS) {
                int base = D_BALANCE + (i - D_BALANCE) / 4 * 4;
                long v = switch (base) {
                    case D_BALANCE -> c == null ? 0 : c.cryptoBalance();
                    case D_HASH -> c == null ? 0 : Math.round(c.hashrate() * 100);
                    case D_REWARD -> c == null || m == null ? 0 : Math.round(c.hashrate() * m.rewardPerHash() * 60 * Wallet.COIN);
                    case D_PRICE -> m == null ? 0 : Math.round(m.price() * 1000);
                    default -> m == null ? 0 : Math.round(m.previous() * 1000);
                };
                return (int) ((v >>> (16 * (i - base))) & 0xFFFF);
            }
            return switch (i) {
                case D_SHARE -> c == null ? 0 : c.miningShare();
                case D_ONLINE -> c == null ? 0 : 1;
                case D_HALVINGS -> m == null ? 0 : m.halvings();
                case D_CLOUD -> c == null ? 0 : Math.min(0xFFFF, c.cloudSeconds());
                default -> 0;
            };
        }

        @Override
        public void set(int i, int value) {}

        @Override
        public int getCount() {
            return D_SIZE;
        }
    }

    private long longAt(int base) {
        long v = 0;
        for (int k = 0; k < 4; k++) v |= (long) (data.get(base + k) & 0xFFFF) << (16 * k);
        return v;
    }

    public int share() {
        return data.get(D_SHARE);
    }

    public boolean online() {
        return data.get(D_ONLINE) != 0;
    }

    public long balance() {
        return longAt(D_BALANCE);
    }

    public double hashrate() {
        return longAt(D_HASH) / 100.0;
    }

    /** Thousandths of a coin per minute. */
    public long rewardPerMinute() {
        return longAt(D_REWARD);
    }

    public double price() {
        return longAt(D_PRICE) / 1000.0;
    }

    public double previousPrice() {
        return longAt(D_PREV) / 1000.0;
    }

    public int halvings() {
        return data.get(D_HALVINGS);
    }

    /** Seconds the network's cloud rental still runs. */
    public int cloudSeconds() {
        return data.get(D_CLOUD) & 0xFFFF;
    }

    public int offerPrice(int i) {
        return data.get(D_OFFERS + i) & 0xFFFF;
    }

    public static boolean isOffer(int slot) {
        return slot >= OFFER && slot < PLAYER;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (isOffer(slotId)) {
            if (clickType == ClickType.PICKUP && console != null) {
                ControllerBlockEntity c = console.getOnlineController();
                if (c != null && CryptoOps.shop(c, slotId - OFFER)) ModSounds.play(console.getLevel(), console.getBlockPos(), ModSounds.TASK_DONE, 0.4f);
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (console == null) return false;
        ControllerBlockEntity c = console.getOnlineController();
        if (c == null || !(console.getLevel() instanceof ServerLevel sl)) return false;
        CryptoMarket m = CryptoMarket.get(sl);
        ItemStack w = wallet.getItem(0);
        boolean ok = switch (id) {
            case B_SHARE_DOWN -> c.setMiningShare(c.miningShare() - 1);
            case B_SHARE_UP -> c.setMiningShare(c.miningShare() + 1);
            case B_TAKE_1 -> CryptoOps.withdraw(c, 1);
            case B_TAKE_10 -> CryptoOps.withdraw(c, 10);
            case B_DEPOSIT -> CryptoOps.deposit(c, 64 * 36);
            case B_SELL_1 -> CryptoOps.sell(c, m, 1);
            case B_SELL_10 -> CryptoOps.sell(c, m, 10);
            case B_BUY_1 -> CryptoOps.buy(c, m, 1);
            case B_BUY_10 -> CryptoOps.buy(c, m, 10);
            case B_TO_WALLET -> CryptoOps.toWallet(c, w, 10);
            case B_FROM_WALLET -> CryptoOps.fromWallet(c, w, player);
            case B_CLOUD -> CryptoOps.rentCloud(c);
            default -> false;
        };
        if (ok) {
            wallet.setChanged();
            if (id > B_SHARE_UP) ModSounds.play(sl, console.getBlockPos(), ModSounds.TASK_DONE, 0.3f);
        }
        return ok;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || isOffer(index)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == WALLET) {
            if (!moveItemStackTo(stack, PLAYER, PLAYER + 36, true)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof WalletItem) {
            if (!moveItemStackTo(stack, WALLET, WALLET + 1, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return console == null || console.stillValid(player);
    }
}
