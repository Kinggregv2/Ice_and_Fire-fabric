package com.github.alexthe666.iceandfire.world.feature;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnRequest;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityCyclops;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import com.github.alexthe666.iceandfire.world.gen.FeaturePlaceContext;
import com.github.alexthe666.iceandfire.world.gen.IafFeature;

public class SpawnWanderingCyclops implements IafFeature {

    public SpawnWanderingCyclops() {
    }

    @Override
    public boolean place(FeaturePlaceContext context) {
        WorldGenLevel worldIn = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();

        position = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, position.offset(8, 0, 8));

        if (IafWorldRegistry.isFarEnoughFromSpawn(worldIn, position)) {
            if (rand.nextInt(IafConfig.spawnWanderingCyclopsChance + 1) == 0 && rand.nextInt(12) == 0) {
                EntityCyclops cyclops = IafEntityRegistry.CYCLOPS.get().create(worldIn.getLevel(), new EntitySpawnRequest(EntitySpawnReason.CHUNK_GENERATION, true));
                cyclops.setPos(position.getX() + 0.5F, position.getY() + 1, position.getZ() + 0.5F);
                cyclops.finalizeSpawn(worldIn, worldIn.getCurrentDifficultyAt(position), EntitySpawnReason.SPAWNER, null);
                worldIn.addFreshEntity(cyclops);
                for (int i = 0; i < 3 + rand.nextInt(3); i++) {
                    Sheep sheep = EntityTypes.SHEEP.create(worldIn.getLevel(), new EntitySpawnRequest(EntitySpawnReason.CHUNK_GENERATION, true));
                    sheep.setPos(position.getX() + 0.5F, position.getY() + 1, position.getZ() + 0.5F);
                    // Port: Sheep#getRandomSheepColor(RandomSource) was replaced by a biome based variant, kept the 1.20.1 logic
                    sheep.setColor(getRandomSheepColor(rand));
                    worldIn.addFreshEntity(sheep);
                }
            }
        }

        return true;
    }

    /** Port: copy of 1.20.1 Sheep#getRandomSheepColor(RandomSource) */
    private static DyeColor getRandomSheepColor(RandomSource random) {
        int i = random.nextInt(100);
        if (i < 5) {
            return DyeColor.BLACK;
        } else if (i < 10) {
            return DyeColor.GRAY;
        } else if (i < 15) {
            return DyeColor.LIGHT_GRAY;
        } else if (i < 18) {
            return DyeColor.BROWN;
        } else {
            return random.nextInt(500) == 0 ? DyeColor.PINK : DyeColor.WHITE;
        }
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return IafWorldRegistry.SPAWN_WANDERING_CYCLOPS.get();
    }
}
