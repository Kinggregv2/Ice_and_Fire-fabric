package com.github.alexthe666.iceandfire.world.feature;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import com.github.alexthe666.iceandfire.world.gen.FeaturePlaceContext;
import com.github.alexthe666.iceandfire.world.gen.IafFeature;

public class SpawnDragonSkeleton implements IafFeature {

    protected EntityType<? extends EntityDragonBase> dragonType;

    public SpawnDragonSkeleton(EntityType<? extends EntityDragonBase> dt) {
        dragonType = dt;
    }

    @Override
    public boolean place(FeaturePlaceContext context) {
        WorldGenLevel worldIn = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();

        position = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, position.offset(8, 0, 8));

        if (IafConfig.generateDragonSkeletons) {
            if (rand.nextInt(IafConfig.generateDragonSkeletonChance + 1) == 0) {
                EntityDragonBase dragon = dragonType.create(worldIn.getLevel(), new EntitySpawnRequest(EntitySpawnReason.CHUNK_GENERATION, true));
                dragon.setPos(position.getX() + 0.5F, position.getY() + 1, position.getZ() + 0.5F);
                int dragonage = 10 + rand.nextInt(100);
                dragon.growDragon(dragonage);
                dragon.modelDeadProgress = 20;
                dragon.setModelDead(true);
                dragon.setDeathStage((dragonage / 5) / 2);
                dragon.setYRot(rand.nextInt(360));
                worldIn.addFreshEntity(dragon);
            }
        }

        return true;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        // Port: one feature type per dragon type (was one Feature instance per type)
        if (dragonType == IafEntityRegistry.LIGHTNING_DRAGON.get()) {
            return IafWorldRegistry.SPAWN_DRAGON_SKELETON_L.get();
        } else if (dragonType == IafEntityRegistry.FIRE_DRAGON.get()) {
            return IafWorldRegistry.SPAWN_DRAGON_SKELETON_F.get();
        }
        return IafWorldRegistry.SPAWN_DRAGON_SKELETON_I.get();
    }
}
