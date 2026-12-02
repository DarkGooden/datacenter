package com.gitgaming.datacenter.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.LongSupplier;

/**
 * The filter of a network device: ghost item slots with an amount each, and switches. Shared by the import and
 * export modules, the Level Emitter and the Stock Keeper, which use different parts of it (see the has* methods).
 * Doubles as the menu's {@link ContainerData}: index 0 holds the switches, then each amount travels as two 15-bit
 * halves (menu data are 16-bit), then the live value (the Level Emitter's current count).
 */
public final class FilterSettings implements ContainerData {
    public static final int IMPORT = 0, EXPORT = 1, EMITTER = 2, STOCK = 3;
    public static final int MAX_AMOUNT = 1_000_000;
    public static final int REDSTONE_IGNORE = 0, REDSTONE_HIGH = 1, REDSTONE_LOW = 2;
    public static final int BUTTON_BLACKLIST = 0, BUTTON_TAGS = 1, BUTTON_REDSTONE = 2, BUTTON_BELOW = 3, BUTTON_AMOUNT = 100;
    /** Amount button steps, in order: id = BUTTON_AMOUNT + slot * steps + step. */
    public static final int[] AMOUNT_STEPS = {1, -1, 64, -64, 1000, -1000};

    private final int kind;
    private final Runnable changed;
    private final SimpleContainer filter;
    private final int[] amounts;
    private boolean blacklist;
    private boolean tagMode;
    private boolean below;
    private int redstone;
    private LongSupplier live = () -> 0;

    public FilterSettings(int kind, Runnable changed) {
        this.kind = kind;
        this.changed = changed;
        this.amounts = new int[slots(kind)];
        this.filter = new SimpleContainer(slots(kind)) {
            @Override
            public void setChanged() {
                super.setChanged();
                changed.run();
            }
        };
    }

    // ---------------------------------------------------------------- what each kind uses

    public static int slots(int kind) {
        return kind == EMITTER ? 1 : 9;
    }

    public static int dataCount(int kind) {
        return 1 + 2 * slots(kind) + 2;
    }

    public static boolean hasBlacklist(int kind) {
        return kind == IMPORT;
    }

    public static boolean hasTags(int kind) {
        return kind != STOCK;
    }

    public static boolean hasRedstone(int kind) {
        return kind != EMITTER;
    }

    public static boolean hasBelow(int kind) {
        return kind == EMITTER;
    }

    // ---------------------------------------------------------------- state

    public int kind() {
        return kind;
    }

    public SimpleContainer filter() {
        return filter;
    }

    public int size() {
        return amounts.length;
    }

    public ItemStack item(int slot) {
        return filter.getItem(slot);
    }

    public int amount(int slot) {
        return amounts[slot];
    }

    public boolean blacklist() {
        return blacklist && hasBlacklist(kind);
    }

    public boolean tagMode() {
        return tagMode && hasTags(kind);
    }

    public boolean below() {
        return below;
    }

    public int redstone() {
        return hasRedstone(kind) ? redstone : REDSTONE_IGNORE;
    }

    /** The value shown live in the menu (the Level Emitter's count). */
    public void setLive(LongSupplier live) {
        this.live = live;
    }

    public boolean isEmpty() {
        for (int i = 0; i < size(); i++) if (!filter.getItem(i).isEmpty()) return false;
        return true;
    }

    /** Does a stack match a filter slot: the same item, or one sharing a tag with it in tag mode? */
    public boolean matches(int slot, ItemStack stack) {
        ItemStack f = filter.getItem(slot);
        if (f.isEmpty() || stack.isEmpty()) return false;
        if (ItemStack.isSameItem(f, stack)) return true;
        return tagMode() && f.getTags().anyMatch(stack::is);
    }

    /** The first slot a stack matches, -1 if none. */
    public int matchIndex(ItemStack stack) {
        for (int i = 0; i < size(); i++) if (matches(i, stack)) return i;
        return -1;
    }

    /** Should the device work, given the redstone signal on its block? */
    public boolean redstoneAllows(Level level, BlockPos pos) {
        return switch (redstone()) {
            case REDSTONE_HIGH -> level.hasNeighborSignal(pos);
            case REDSTONE_LOW -> !level.hasNeighborSignal(pos);
            default -> true;
        };
    }

    /** A menu button (see the BUTTON_ constants); false if this kind has no such button. */
    public boolean press(int id) {
        if (id == BUTTON_BLACKLIST && hasBlacklist(kind)) blacklist = !blacklist;
        else if (id == BUTTON_TAGS && hasTags(kind)) tagMode = !tagMode;
        else if (id == BUTTON_REDSTONE && hasRedstone(kind)) redstone = (redstone + 1) % 3;
        else if (id == BUTTON_BELOW && hasBelow(kind)) below = !below;
        else if (id >= BUTTON_AMOUNT && id < BUTTON_AMOUNT + size() * AMOUNT_STEPS.length) {
            int k = id - BUTTON_AMOUNT;
            int slot = k / AMOUNT_STEPS.length;
            amounts[slot] = (int) Math.max(0, Math.min(MAX_AMOUNT, (long) amounts[slot] + AMOUNT_STEPS[k % AMOUNT_STEPS.length]));
        } else return false;
        changed.run();
        return true;
    }

    // ---------------------------------------------------------------- ContainerData

    public static int flags(ContainerData d) {
        return d.get(0);
    }

    public static int amount(ContainerData d, int slot) {
        return (d.get(1 + 2 * slot) & 0x7FFF) | ((d.get(2 + 2 * slot) & 0x7FFF) << 15);
    }

    public static long live(ContainerData d, int kind) {
        int i = 1 + 2 * slots(kind);
        return (d.get(i) & 0x7FFF) | ((long) (d.get(i + 1) & 0x7FFF) << 15);
    }

    @Override
    public int get(int index) {
        if (index == 0) return (blacklist() ? 1 : 0) | (tagMode() ? 2 : 0) | (redstone() << 2) | (below ? 16 : 0);
        int i = index - 1;
        if (i < 2 * size()) {
            int a = amounts[i / 2];
            return i % 2 == 0 ? a & 0x7FFF : (a >> 15) & 0x7FFF;
        }
        long v = Math.max(0, Math.min((1L << 30) - 1, live.getAsLong()));
        return i == 2 * size() ? (int) (v & 0x7FFF) : (int) ((v >> 15) & 0x7FFF);
    }

    @Override
    public void set(int index, int value) {
    }

    @Override
    public int getCount() {
        return dataCount(kind);
    }

    // ---------------------------------------------------------------- persistence (same keys as the 0.6.1 modules)

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag f = new CompoundTag();
        ContainerHelper.saveAllItems(f, filter.getItems(), registries);
        tag.put("filter", f);
        tag.putBoolean("blacklist", blacklist);
        tag.putBoolean("tagMode", tagMode);
        tag.putBoolean("below", below);
        tag.putInt("redstone", redstone);
        tag.putIntArray("amounts", amounts);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        filter.clearContent();
        if (tag.contains("filter")) ContainerHelper.loadAllItems(tag.getCompound("filter"), filter.getItems(), registries);
        blacklist = tag.getBoolean("blacklist");
        tagMode = tag.getBoolean("tagMode");
        below = tag.getBoolean("below");
        redstone = Math.floorMod(tag.getInt("redstone"), 3);
        int[] a = tag.getIntArray("amounts");
        for (int i = 0; i < size(); i++) amounts[i] = i < a.length ? Math.max(0, Math.min(MAX_AMOUNT, a[i])) : 0;
    }
}
