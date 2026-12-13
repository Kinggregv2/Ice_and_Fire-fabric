package com.github.alexthe666.iceandfire.world.gen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Port: in 26.x {@link Feature} is an interface (configured features are the feature instances themselves, the
 * feature type is the registered MapCodec). The mod's features have no configuration, so their codecs are unit codecs
 * registered in {@link com.github.alexthe666.iceandfire.world.IafWorldRegistry}.
 */
public interface IafFeature extends Feature {
    boolean place(FeaturePlaceContext context);

    @Override
    default boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        return place(new FeaturePlaceContext(level, chunkGenerator, random, origin));
    }
}
