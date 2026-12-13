package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.config.BiomeConfig;
import com.github.alexthe666.iceandfire.entity.*;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;

import static com.github.alexthe666.iceandfire.entity.IafEntityRegistry.*;

/**
 * Port: the Forge biome modifier {@code iceandfire:iaf_mob_spawns} (which called {@code IafEntityRegistry#addSpawners})
 * is replaced by a Fabric biome modification with the same selection logic, weights and group sizes.
 * The spawn placements (were registered in {@code IafEntityRegistry#commonSetup}, FMLCommonSetupEvent) are registered here too.
 */
public class IafMobSpawnBiomeModifier {

    public IafMobSpawnBiomeModifier() {
    }

    public static void init() {
        registerSpawnPlacements();
        BiomeModifications.create(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "iaf_mob_spawns"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.all(), (selection, modification) -> addSpawners(selection.getBiomeHolder(), modification.getMobSpawnSettings()));
    }

    /** Port: copy of {@code IafEntityRegistry#commonSetup} */
    public static void registerSpawnPlacements() {
        SpawnPlacements.register(HIPPOGRYPH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntityHippogryph::checkMobSpawnRules);
        SpawnPlacements.register(TROLL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntityTroll::canTrollSpawnOn);
        SpawnPlacements.register(DREAD_LICH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntityDreadLich::canLichSpawnOn);
        SpawnPlacements.register(COCKATRICE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntityCockatrice::checkMobSpawnRules);
        SpawnPlacements.register(AMPHITHERE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, EntityAmphithere::canAmphithereSpawnOn);
    }

    /** Port: SpawnerData takes an IntProvider instead of min / max count (same conversion as vanilla MobSpawnSettings.Builder) */
    private static IntProvider count(int minCount, int maxCount) {
        return minCount == maxCount ? new ConstantInt(minCount) : new UniformInt(minCount, maxCount);
    }

    /** Port: copy of {@code IafEntityRegistry#addSpawners} using the Fabric spawn settings context */
    public static void addSpawners(Holder<Biome> biome, BiomeModificationContext.MobSpawnSettingsContext builder) {
        if (IafConfig.spawnHippogryphs && BiomeConfig.test(BiomeConfig.hippogryphBiomes, biome)) {
            builder.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(IafEntityRegistry.HIPPOGRYPH.get(), count(1, 1)), IafConfig.hippogryphSpawnRate);
            LOADED_ENTITIES.put("HIPPOGRYPH", true);
        }
        if (IafConfig.spawnLiches && BiomeConfig.test(BiomeConfig.mausoleumBiomes, biome)) {
            builder.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(IafEntityRegistry.DREAD_LICH.get(), count(1, 1)), IafConfig.lichSpawnRate);
            LOADED_ENTITIES.put("DREAD_LICH", true);
        }
        if (IafConfig.spawnCockatrices && BiomeConfig.test(BiomeConfig.cockatriceBiomes, biome)) {
            builder.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(IafEntityRegistry.COCKATRICE.get(), count(1, 2)), IafConfig.cockatriceSpawnRate);
            LOADED_ENTITIES.put("COCKATRICE", true);
        }
        if (IafConfig.spawnAmphitheres && BiomeConfig.test(BiomeConfig.amphithereBiomes, biome)) {
            builder.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(IafEntityRegistry.AMPHITHERE.get(), count(1, 3)), IafConfig.amphithereSpawnRate);
            LOADED_ENTITIES.put("AMPHITHERE", true);
        }
        if (IafConfig.spawnTrolls && (
                BiomeConfig.test(BiomeConfig.forestTrollBiomes, biome) ||
                BiomeConfig.test(BiomeConfig.snowyTrollBiomes, biome) ||
                BiomeConfig.test(BiomeConfig.mountainTrollBiomes, biome)
        )) {
            builder.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(IafEntityRegistry.TROLL.get(), count(1, 3)), IafConfig.trollSpawnRate);
            if (BiomeConfig.test(BiomeConfig.forestTrollBiomes, biome)) LOADED_ENTITIES.put("TROLL_F", true);
            if (BiomeConfig.test(BiomeConfig.snowyTrollBiomes, biome)) LOADED_ENTITIES.put("TROLL_S", true);
            if (BiomeConfig.test(BiomeConfig.mountainTrollBiomes, biome)) LOADED_ENTITIES.put("TROLL_M", true);
        }
    }
}
