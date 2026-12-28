package tidal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;

public final class PalmTree {
    /** Gacher variant: {kando height, koto block baka, patar length}. Ekhane line add/edit koro. */
    private static final int[][] SHAPES = {
            {6, 2, 4},
            {8, 3, 5},
            {5, 1, 3},
            {9, 4, 5},
    };

    public static boolean grow(WorldGenLevel level, BlockPos base, RandomSource random) {
        int[] shape = SHAPES[random.nextInt(SHAPES.length)];
        int height = shape[0], bend = shape[1], length = shape[2];
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);

        // jayga na thakle gach hobe na (base e sapling thakte pare)
        for (int y = 1; y <= height + 1; y++) {
            if (!level.getBlockState(base.above(y).relative(dir, offset(y, height, bend))).canBeReplaced()) {
                return false;
            }
        }

        BlockPos top = base;
        int previous = 0;
        for (int y = 0; y < height; y++) {
            int now = offset(y, height, bend);
            if (now != previous) log(level, base.above(y).relative(dir, previous)); // fak na thake
            top = base.above(y).relative(dir, now);
            log(level, top);
            previous = now;
        }

        leaf(level, top.above());
        leaf(level, top.above(2));
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Direction turn = side.getClockWise();
            for (int i = 1; i <= length; i++) {
                leaf(level, top.relative(side, i).above(droop(i, length)));
                if (i < length) leaf(level, top.relative(side, i).relative(turn, i).above(droop(i, length - 1)));
            }
            if (random.nextFloat() < 0.6F && level.getBlockState(top.relative(side)).canBeReplaced()) {
                level.setBlock(top.relative(side), TidalOcean.coconut.defaultBlockState(), 3);
            }
        }
        return true;
    }

    private static int offset(int y, int height, int bend) {
        float t = Math.min(1F, (float) y / (height - 1));
        return Math.round(bend * t * t);
    }

    private static int droop(int i, int length) {
        int half = length / 2;
        return i <= half ? 1 : 1 - (i - half);
    }

    private static void log(WorldGenLevel level, BlockPos pos) {
        level.setBlock(pos, TidalOcean.log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 3);
    }

    private static void leaf(WorldGenLevel level, BlockPos pos) {
        if (level.getBlockState(pos).canBeReplaced()) {
            level.setBlock(pos, TidalOcean.leaves.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 3);
        }
    }
}
