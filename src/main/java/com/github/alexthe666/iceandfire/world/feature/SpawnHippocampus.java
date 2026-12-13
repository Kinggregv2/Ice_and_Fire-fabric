package com.github.alexthe666.iceandfire.world.feature;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityHippocampus;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import com.github.alexthe666.iceandfire.world.gen.FeaturePlaceContext;
import com.github.alexthe666.iceandfire.world.gen.IafFeature;
import net.minecraft.world.level.material.Fluids;

public class SpawnHippocampus implements IafFeature {

    public SpawnHippocampus() {
    }

    @Override
    public boolean place(FeaturePlaceContext context) {
        WorldGenLevel worldIn = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();

        position = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, position.offset(8, 0, 8));
        BlockPos oceanPos = worldIn.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, position.offset(8, 0, 8));

        if (rand.nextInt(IafConfig.hippocampusSpawnChance + 1) == 0) {
            for (int i = 0; i < rand.nextInt(5); i++) {
                BlockPos pos = oceanPos.offset(rand.nextInt(10) - 5, rand.nextInt(30), rand.nextInt(10) - 5);
                if (worldIn.getFluidState(pos).getType() == Fluids.WATER) {
                    EntityHippocampus campus = IafEntityRegistry.HIPPOCAMPUS.get().create(worldIn.getLevel(), new EntitySpawnRequest(EntitySpawnReason.CHUNK_GENERATION, true));
                    campus.setVariant(rand.nextInt(6));
                    campus.snapTo(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, 0, 0);
                    worldIn.addFreshEntity(campus);
                }
            }
        }

        return true;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return IafWorldRegistry.SPAWN_HIPPOCAMPUS.get();
    }
}
