package com.gitgaming.datacenter.storage;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The network's fluids on some LUNs as an {@link IFluidHandler}: one tank per stored fluid plus an empty one to fill.
 * Fluids are stored as {@link FluidUnits fluid drops}. {@code only}, when set, limits it to one fluid (used to fill a
 * container from a terminal click). The tank list is rebuilt at most once per tick.
 */
public class NetworkFluidHandler implements IFluidHandler {
    private final Supplier<ControllerBlockEntity> controller;
    private final java.util.function.IntSupplier mask;
    @Nullable
    private final FluidStack only;
    private List<FluidStack> tanks = List.of();
    private long tanksTick = Long.MIN_VALUE;

    public NetworkFluidHandler(Supplier<ControllerBlockEntity> controller, java.util.function.IntSupplier mask, @Nullable FluidStack only) {
        this.controller = controller;
        this.mask = mask;
        this.only = only;
    }

    private boolean allowed(FluidStack f) {
        return only == null || FluidStack.isSameFluidSameComponents(only, f);
    }

    private List<FluidStack> tanks() {
        ControllerBlockEntity c = controller.get();
        if (c == null || c.getLevel() == null) return List.of();
        long now = c.getLevel().getGameTime();
        if (now != tanksTick) {
            tanksTick = now;
            List<FluidStack> list = new ArrayList<>();
            for (Map.Entry<ItemKey, Long> e : c.contents(mask.getAsInt()).entrySet()) {
                if (!FluidUnits.isFluid(e.getKey().stack())) continue;
                FluidStack f = FluidUnits.fluid(e.getKey().stack(), (int) Math.min(Integer.MAX_VALUE, e.getValue()));
                if (!f.isEmpty() && allowed(f)) list.add(f);
            }
            tanks = list;
        }
        return tanks;
    }

    @Override
    public int getTanks() {
        return tanks().size() + 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        List<FluidStack> t = tanks();
        return tank >= 0 && tank < t.size() ? t.get(tank).copy() : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return allowed(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        ControllerBlockEntity c = controller.get();
        if (c == null || resource.isEmpty() || !allowed(resource)) return 0;
        ItemStack template = FluidUnits.template(resource);
        int done = (int) c.insert(template, resource.getAmount(), action.simulate(), mask.getAsInt());
        if (done > 0 && action.execute()) tanksTick = Long.MIN_VALUE;
        return done;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        ControllerBlockEntity c = controller.get();
        if (c == null || resource.isEmpty() || !allowed(resource)) return FluidStack.EMPTY;
        int done = (int) c.extract(FluidUnits.template(resource), resource.getAmount(), action.simulate(), mask.getAsInt());
        if (done > 0 && action.execute()) tanksTick = Long.MIN_VALUE;
        return done <= 0 ? FluidStack.EMPTY : resource.copyWithAmount(done);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (FluidStack f : tanks()) {
            FluidStack got = drain(f.copyWithAmount(maxDrain), action);
            if (!got.isEmpty()) return got;
        }
        return FluidStack.EMPTY;
    }
}
