package tidal;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

public class PalmFeature implements Feature {
    public static final PalmFeature INSTANCE = new PalmFeature();
    public static final MapCodec<PalmFeature> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<PalmFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (random.nextInt(2) != 0) return false; // gach kom/beshi korte ekhane bodlao
        for (int tries = 0; tries < 12; tries++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
            // sudhu beach er sand e
            if (level.getBlockState(pos.below()).is(BlockTags.SAND) && PalmTree.grow(level, pos, random)) {
                return true;
            }
        }
        return false;
    }
}
