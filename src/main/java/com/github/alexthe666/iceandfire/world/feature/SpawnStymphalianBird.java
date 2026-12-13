package com.github.alexthe666.iceandfire.world.feature;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityStymphalianBird;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import com.github.alexthe666.iceandfire.world.gen.FeaturePlaceContext;
import com.github.alexthe666.iceandfire.world.gen.IafFeature;

public class SpawnStymphalianBird implements IafFeature {

    public SpawnStymphalianBird() {
    }

    @Override
    public boolean place(FeaturePlaceContext context) {
        WorldGenLevel worldIn = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();

        position = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, position.offset(8, 0, 8));

        if (IafWorldRegistry.isFarEnoughFromSpawn(worldIn, position) && rand.nextInt(IafConfig.stymphalianBirdSpawnChance + 1) == 0) {
            for (int i = 0; i < 4 + rand.nextInt(4); i++) {
                BlockPos pos = position.offset(rand.nextInt(10) - 5, 0, rand.nextInt(10) - 5);
                pos = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, pos);
                if (worldIn.getBlockState(pos.below()).canOcclude()) {
                    EntityStymphalianBird bird = IafEntityRegistry.STYMPHALIAN_BIRD.get().create(worldIn.getLevel(), new EntitySpawnRequest(EntitySpawnReason.CHUNK_GENERATION, true));
                    bird.snapTo(pos.getX() + 0.5F, pos.getY() + 1.5F, pos.getZ() + 0.5F, 0, 0);
                    worldIn.addFreshEntity(bird);

                }
            }
        }

        return true;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return IafWorldRegistry.SPAWN_STYMPHALIAN_BIRD.get();
    }
}
