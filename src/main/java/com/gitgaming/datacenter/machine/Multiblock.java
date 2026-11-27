package com.gitgaming.datacenter.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * A fixed structure checked around a controller block. The pattern is given as {@code layers[y][z]} strings whose
 * characters are x: layer 0 is the bottom, row 0 the front (the controller's face) and column 0 the left side as
 * seen by a player looking at the controller. {@code 'C'} marks the controller, {@code ' '} accepts anything.
 */
public final class Multiblock {
    /** One kind of block in the pattern. quality is -1 for blocks that do not set the structure's quality. */
    public record Key(Component name, Predicate<BlockState> test, ToIntFunction<BlockState> quality) {
        public Key(Component name, Predicate<BlockState> test) {
            this(name, test, s -> -1);
        }
    }

    /** x, y, z are pattern coordinates of the first wrong block, or -1 when the structure is complete. */
    public record Result(boolean formed, int quality, int x, int y, int z, char expected) {
        public static final Result NONE = new Result(false, -1, -1, -1, -1, ' ');
    }

    private final String[][] layers;
    private final Map<Character, Key> keys = new LinkedHashMap<>();
    private int cx, cy, cz;

    public Multiblock(String[][] layers) {
        this.layers = layers;
        for (int y = 0; y < layers.length; y++) {
            for (int z = 0; z < layers[y].length; z++) {
                int x = layers[y][z].indexOf('C');
                if (x >= 0) {
                    cx = x;
                    cy = y;
                    cz = z;
                }
            }
        }
    }

    public Multiblock key(char c, Key key) {
        keys.put(c, key);
        return this;
    }

    public String[][] layers() {
        return layers;
    }

    public Map<Character, Key> keys() {
        return keys;
    }

    public int width() {
        return layers[0][0].length();
    }

    public int height() {
        return layers.length;
    }

    public int depth() {
        return layers[0].length;
    }

    /** Number of blocks of a key in the whole structure (for the blueprint). */
    public int count(char c) {
        int n = 0;
        for (String[] layer : layers) for (String row : layer) for (char ch : row.toCharArray()) if (ch == c) n++;
        return n;
    }

    public BlockPos worldPos(BlockPos controller, Direction facing, int x, int y, int z) {
        Direction back = facing.getOpposite();
        Direction right = facing.getCounterClockWise();
        return controller.relative(right, x - cx).relative(Direction.UP, y - cy).relative(back, z - cz);
    }

    public Result check(Level level, BlockPos controller, Direction facing) {
        int quality = -1;
        for (int y = 0; y < layers.length; y++) {
            for (int z = 0; z < layers[y].length; z++) {
                String row = layers[y][z];
                for (int x = 0; x < row.length(); x++) {
                    char c = row.charAt(x);
                    if (c == ' ' || c == 'C') continue;
                    Key key = keys.get(c);
                    BlockState state = level.getBlockState(worldPos(controller, facing, x, y, z));
                    if (key == null || !key.test.test(state)) return new Result(false, -1, x, y, z, c);
                    int q = key.quality.applyAsInt(state);
                    if (q >= 0) quality = quality < 0 ? q : Math.min(quality, q);
                }
            }
        }
        return new Result(true, quality, -1, -1, -1, ' ');
    }
}
