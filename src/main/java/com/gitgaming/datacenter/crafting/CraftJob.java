package com.gitgaming.datacenter.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** A queued autocrafting request: crafting steps in dependency order and how far along they are. */
public final class CraftJob {
    public record Step(ResourceLocation recipe, int runs) {}

    private final ItemStack target;
    private final long amount;
    private final List<ResourceLocation> recipes = new ArrayList<>();
    private final List<Integer> remaining = new ArrayList<>();
    private int totalRuns;
    private int doneRuns;
    private boolean waiting;
    /** Furnace steps: items of the current step sitting in furnaces, not yet collected. */
    private int dispatched;
    /** Machine steps: result items collected that do not add up to a whole run yet (recipes giving 2+ per run). */
    private int collectedItems;
    /** Ticks since this job last made progress (see craftStallTimeout). */
    private int idle;

    public CraftJob(ItemStack target, long amount, List<Step> steps) {
        this.target = target.copyWithCount(1);
        this.amount = amount;
        int total = 0;
        for (Step s : steps) {
            recipes.add(s.recipe());
            remaining.add(s.runs());
            total += s.runs();
        }
        this.totalRuns = total;
    }

    public ItemStack target() {
        return target;
    }

    public long amount() {
        return amount;
    }

    /** @return the recipe to run next, or null when the job is done. */
    public ResourceLocation current() {
        while (!recipes.isEmpty() && remaining.get(0) <= 0) {
            recipes.remove(0);
            remaining.remove(0);
            dispatched = 0;
            collectedItems = 0;
        }
        return recipes.isEmpty() ? null : recipes.get(0);
    }

    public int remainingRuns() {
        return recipes.isEmpty() ? 0 : remaining.get(0);
    }

    public int dispatched() {
        return dispatched;
    }

    public void addDispatched(int n) {
        dispatched += n;
    }

    /** Furnace results came back: those runs are done. */
    public void collected(int runs) {
        int n = Math.min(runs, remainingRuns());
        remaining.set(0, remaining.get(0) - n);
        doneRuns += n;
        dispatched = Math.max(0, dispatched - n);
    }

    /** Machine results came back: every {@code perRun} items make one finished run. */
    public void collectedItems(int items, int perRun) {
        collectedItems += items;
        int runs = collectedItems / perRun;
        if (runs > 0) {
            collectedItems -= runs * perRun;
            collected(runs);
        }
        if (remainingRuns() <= 0) collectedItems = 0;
    }

    public int idleTicks() {
        return idle;
    }

    /** Counts one tick: resets the stall clock on progress, else advances it. */
    public void tickIdle(boolean progress) {
        idle = progress ? 0 : idle + 1;
    }

    public void ranOnce() {
        remaining.set(0, remaining.get(0) - 1);
        doneRuns++;
    }

    /** Skips the current step (its recipe no longer exists). */
    public void skipStep() {
        if (!recipes.isEmpty()) {
            doneRuns += remaining.get(0);
            recipes.remove(0);
            remaining.remove(0);
            dispatched = 0;
            collectedItems = 0;
        }
    }

    public boolean isDone() {
        return current() == null;
    }

    public int progressPercent() {
        return totalRuns == 0 ? 100 : (int) (100L * doneRuns / totalRuns);
    }

    public boolean isWaiting() {
        return waiting;
    }

    public void setWaiting(boolean waiting) {
        this.waiting = waiting;
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("target", target.save(registries));
        tag.putLong("amount", amount);
        tag.putInt("total", totalRuns);
        tag.putInt("done", doneRuns);
        tag.putInt("dispatched", dispatched);
        tag.putInt("collectedItems", collectedItems);
        tag.putInt("idle", idle);
        ListTag list = new ListTag();
        for (int i = 0; i < recipes.size(); i++) {
            CompoundTag s = new CompoundTag();
            s.putString("recipe", recipes.get(i).toString());
            s.putInt("runs", remaining.get(i));
            list.add(s);
        }
        tag.put("steps", list);
        return tag;
    }

    public static CraftJob load(CompoundTag tag, HolderLookup.Provider registries) {
        ItemStack target = ItemStack.parseOptional(registries, tag.getCompound("target"));
        List<Step> steps = new ArrayList<>();
        ListTag list = tag.getList("steps", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag s = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(s.getString("recipe"));
            if (id != null) steps.add(new Step(id, s.getInt("runs")));
        }
        CraftJob job = new CraftJob(target, tag.getLong("amount"), steps);
        job.doneRuns = tag.getInt("done");
        job.dispatched = tag.getInt("dispatched");
        job.collectedItems = tag.getInt("collectedItems");
        job.idle = tag.getInt("idle");
        job.totalRuns = Math.max(job.totalRuns, tag.getInt("total"));
        return job;
    }
}
