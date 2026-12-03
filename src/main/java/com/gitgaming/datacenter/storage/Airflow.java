package com.gitgaming.datacenter.storage;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.ContainmentPanelBlock;
import com.gitgaming.datacenter.block.CoolingFanBlock;
import com.gitgaming.datacenter.block.ServerRackBlock;
import com.gitgaming.datacenter.block.StorageArrayBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hot / cold aisle rules. Equipment breathes in at the front (cold aisle, the side with the door) and exhausts
 * at the back (hot aisle).
 * <ul>
 *   <li>An in-row cooling unit cools best when it faces the same way as the equipment it touches: it blows cold
 *       air into the cold aisle. Side-on it does {@code aisleSideCooling}, facing the hot aisle
 *       {@code aisleWrongCooling}.</li>
 *   <li>Recirculation: when the exhaust of another rack or array blows into this one's intake (a rack facing the
 *       same way within 2 blocks in front), this one heats {@code recirculationHeat} times faster.</li>
 *   <li>Containment: an aisle roofed with Containment Panels keeps cold and hot air apart, so air cooling (units
 *       and chillers) works {@code containmentBonus} better for each contained aisle.</li>
 * </ul>
 */
public final class Airflow {
    private Airflow() {}

    /** How well a cooling unit facing {@code fan} cools equipment facing {@code front}: 1, side or wrong factor. */
    public static double fanFactor(Direction fan, Direction front) {
        if (fan == front) return 1.0;
        if (fan == front.getOpposite()) return Config.AISLE_WRONG_COOLING.get();
        return Config.AISLE_SIDE_COOLING.get();
    }

    /** Effective cooling units touching {@code pos} (and {@code pos.above()} when {@code tall}), weighted by aisle. */
    public static double fans(Level level, BlockPos pos, Direction front, boolean tall) {
        double n = 0;
        BlockPos top = pos.above();
        for (Direction d : Direction.values()) {
            if (d != Direction.UP || !tall) n += fan(level.getBlockState(pos.relative(d)), front);
            if (tall && d != Direction.DOWN) n += fan(level.getBlockState(top.relative(d)), front);
        }
        return n;
    }

    private static double fan(BlockState s, Direction front) {
        if (!(s.getBlock() instanceof CoolingFanBlock)) return 0;
        return fanFactor(s.getValue(HorizontalDirectionalBlock.FACING), front);
    }

    /** True when another rack or array exhausts straight into this equipment's intake. */
    public static boolean recirculating(Level level, BlockPos pos, Direction front) {
        for (int i = 1; i <= 2; i++) {
            BlockPos p = pos.relative(front, i);
            BlockState s = level.getBlockState(p);
            boolean equipment = s.getBlock() instanceof ServerRackBlock || s.getBlock() instanceof StorageArrayBlock;
            if (equipment) return s.getValue(HorizontalDirectionalBlock.FACING) == front;
            if (!s.isAir() && s.isCollisionShapeFullBlock(level, p)) return false; // a wall or containment panel
        }
        return false;
    }

    /** Containment bits: {@link #COLD} when the aisle in front is roofed with Containment Panels, {@link #HOT} behind. */
    public static final int COLD = 1, HOT = 2;

    /**
     * Which aisles of the equipment at {@code pos} ({@code height} blocks tall) are contained: the aisle cell next to
     * it is open and, going up from the equipment's top, the first block within 3 is a Containment Panel.
     */
    public static int containment(Level level, BlockPos pos, Direction front, int height) {
        return (contained(level, pos, front, height) ? COLD : 0) | (contained(level, pos, front.getOpposite(), height) ? HOT : 0);
    }

    private static boolean contained(Level level, BlockPos pos, Direction side, int height) {
        BlockPos aisle = pos.relative(side);
        if (level.getBlockState(aisle).isCollisionShapeFullBlock(level, aisle)) return false;
        for (int h = height; h < height + 3; h++) {
            BlockState s = level.getBlockState(aisle.above(h));
            if (s.getBlock() instanceof ContainmentPanelBlock) return true;
            if (!s.isAir()) return false;
        }
        return false;
    }

    /** Air cooling multiplier from containment: +{@code containmentBonus} per contained aisle. */
    public static double containmentFactor(int bits) {
        return 1.0 + Config.CONTAINMENT_BONUS.get() * Integer.bitCount(bits & (COLD | HOT));
    }

    public static double heatFactor(boolean recirculating) {
        return recirculating ? Config.RECIRCULATION_HEAT.get() : 1.0;
    }
}
