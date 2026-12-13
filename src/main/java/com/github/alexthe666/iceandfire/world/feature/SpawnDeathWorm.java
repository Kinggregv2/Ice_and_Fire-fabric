package com.github.alexthe666.iceandfire.world.feature;

import net.minecraft.world.entity.EntitySpawnRequest;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import com.github.alexthe666.iceandfire.world.gen.FeaturePlaceContext;
import com.github.alexthe666.iceandfire.world.gen.IafFeature;

public class SpawnDeathWorm implements IafFeature {

    public SpawnDeathWorm() {
    }

    @Override
    public boolean place(FeaturePlaceContext context) {
        WorldGenLevel worldIn = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();
        position = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, position.offset(8, 0, 8));

        if (IafWorldRegistry.isFarEnoughFromSpawn(worldIn, position)) {
            if (rand.nextInt(IafConfig.deathWormSpawnRate + 1) == 0) {
                EntityDeathWorm deathWorm = IafEntityRegistry.DEATH_WORM.get().create(worldIn.getLevel(), new EntitySpawnRequest(EntitySpawnReason.CHUNK_GENERATION, true));
                deathWorm.setPos(position.getX() + 0.5F, position.getY() + 1, position.getZ() + 0.5F);
                deathWorm.finalizeSpawn(worldIn, worldIn.getCurrentDifficultyAt(position), EntitySpawnReason.CHUNK_GENERATION, null, null);
                worldIn.addFreshEntity(deathWorm);
            }
        }

        return true;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return IafWorldRegistry.SPAWN_DEATH_WORM.get();
    }
}
