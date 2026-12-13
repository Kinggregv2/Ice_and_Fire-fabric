package com.github.alexthe666.iceandfire.world;

import net.minecraft.core.registries.Registries;
import com.github.alexthe666.iceandfire.citadel.config.biome.SpawnBiomeData;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.config.BiomeConfig;
import com.github.alexthe666.iceandfire.datagen.IafPlacedFeatures;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.world.feature.*;
import com.github.alexthe666.iceandfire.world.gen.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.LevelData;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;
import com.github.alexthe666.iceandfire.compat.forge.DeferredRegister;
import com.github.alexthe666.iceandfire.compat.forge.RegistryObject;

import java.util.*;
import java.util.function.Supplier;

public class IafWorldRegistry {
    // Port: feature types are registered as MapCodecs (registry worldgen/feature_type); the configured features (worldgen/feature) are data driven
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, IceAndFire.MODID);

    public static final RegistryObject<MapCodec<WorldGenFireDragonRoosts>> FIRE_DRAGON_ROOST = register("fire_dragon_roost", () -> new WorldGenFireDragonRoosts());
    public static final RegistryObject<MapCodec<WorldGenIceDragonRoosts>> ICE_DRAGON_ROOST = register("ice_dragon_roost", () -> new WorldGenIceDragonRoosts());
    public static final RegistryObject<MapCodec<WorldGenLightningDragonRoosts>> LIGHTNING_DRAGON_ROOST = register("lightning_dragon_roost", () -> new WorldGenLightningDragonRoosts());
    public static final RegistryObject<MapCodec<WorldGenFireDragonCave>> FIRE_DRAGON_CAVE = register("fire_dragon_cave", () -> new WorldGenFireDragonCave());
    public static final RegistryObject<MapCodec<WorldGenIceDragonCave>> ICE_DRAGON_CAVE = register("ice_dragon_cave", () -> new WorldGenIceDragonCave());
    public static final RegistryObject<MapCodec<WorldGenLightningDragonCave>> LIGHTNING_DRAGON_CAVE = register("lightning_dragon_cave", () -> new WorldGenLightningDragonCave());
    //TODO: Should be a structure
    public static final RegistryObject<MapCodec<WorldGenCyclopsCave>> CYCLOPS_CAVE = register("cyclops_cave", () -> new WorldGenCyclopsCave());
    public static final RegistryObject<MapCodec<WorldGenPixieVillage>> PIXIE_VILLAGE = register("pixie_village", () -> new WorldGenPixieVillage());
    public static final RegistryObject<MapCodec<WorldGenSirenIsland>> SIREN_ISLAND = register("siren_island", () -> new WorldGenSirenIsland());
    public static final RegistryObject<MapCodec<WorldGenHydraCave>> HYDRA_CAVE = register("hydra_cave", () -> new WorldGenHydraCave());
    public static final RegistryObject<MapCodec<WorldGenMyrmexHive>> MYRMEX_HIVE_DESERT = register("myrmex_hive_desert", () -> new WorldGenMyrmexHive(false, false));
    public static final RegistryObject<MapCodec<WorldGenMyrmexHive>> MYRMEX_HIVE_JUNGLE = register("myrmex_hive_jungle", () -> new WorldGenMyrmexHive(false, true));
    public static final RegistryObject<MapCodec<SpawnDeathWorm>> SPAWN_DEATH_WORM = register("spawn_death_worm", () -> new SpawnDeathWorm());
    public static final RegistryObject<MapCodec<SpawnDragonSkeleton>> SPAWN_DRAGON_SKELETON_L = register("spawn_dragon_skeleton_lightning", () -> new SpawnDragonSkeleton(IafEntityRegistry.LIGHTNING_DRAGON.get()));
    public static final RegistryObject<MapCodec<SpawnDragonSkeleton>> SPAWN_DRAGON_SKELETON_F = register("spawn_dragon_skeleton_fire", () -> new SpawnDragonSkeleton(IafEntityRegistry.FIRE_DRAGON.get()));
    public static final RegistryObject<MapCodec<SpawnDragonSkeleton>> SPAWN_DRAGON_SKELETON_I = register("spawn_dragon_skeleton_ice", () -> new SpawnDragonSkeleton(IafEntityRegistry.ICE_DRAGON.get()));
    public static final RegistryObject<MapCodec<SpawnHippocampus>> SPAWN_HIPPOCAMPUS = register("spawn_hippocampus", () -> new SpawnHippocampus());
    public static final RegistryObject<MapCodec<SpawnSeaSerpent>> SPAWN_SEA_SERPENT = register("spawn_sea_serpent", () -> new SpawnSeaSerpent());
    public static final RegistryObject<MapCodec<SpawnStymphalianBird>> SPAWN_STYMPHALIAN_BIRD = register("spawn_stymphalian_bird", () -> new SpawnStymphalianBird());
    public static final RegistryObject<MapCodec<SpawnWanderingCyclops>> SPAWN_WANDERING_CYCLOPS = register("spawn_wandering_cyclops", () -> new SpawnWanderingCyclops());


    // Port: registers a unit codec creating the (configuration-less) feature
    private static <F extends Feature> RegistryObject<MapCodec<F>> register(final String name, final Supplier<? extends F> supplier) {
        return FEATURES.register(name, () -> MapCodec.<F>unit(() -> supplier.get()));
    }

    public static boolean isFarEnoughFromSpawn(final LevelAccessor level, final BlockPos position) {
        LevelData spawnPoint = level.getLevelData();
        // Port: getXSpawn / getZSpawn -> respawn data
        // Fix: the original used the spawn Y coordinate (getYSpawn) as the Z coordinate, so the distance check was made
        // against the wrong point and dangerous structures could generate right next to the world spawn
        BlockPos spawnPos = spawnPoint.getRespawnData().pos();
        BlockPos spawnRelative = new BlockPos(spawnPos.getX(), position.getY(), spawnPos.getZ());
        return !spawnRelative.closerThan(position, IafConfig.dangerousWorldGenDistanceLimit);
    }

    public static boolean isFarEnoughFromDangerousGen(final ServerLevelAccessor level, final BlockPos position, final String id) {
        return isFarEnoughFromDangerousGen(level, position, id, IafWorldData.FeatureType.SURFACE);
    }

    public static boolean isFarEnoughFromDangerousGen(final ServerLevelAccessor level, final BlockPos position, final String id, final IafWorldData.FeatureType type) {
        IafWorldData data = IafWorldData.get(level.getLevel());
        return data.check(type, position, id);
    }

    public static final Map<String, Boolean> LOADED_FEATURES = new HashMap<>(32);
    static {
        LOADED_FEATURES.put("iceandfire:fire_lily", false);
        LOADED_FEATURES.put("iceandfire:frost_lily", false);
        LOADED_FEATURES.put("iceandfire:lightning_lily", false);
        LOADED_FEATURES.put("iceandfire:silver_ore", false);
        LOADED_FEATURES.put("iceandfire:sapphire_ore", false);
        LOADED_FEATURES.put("iceandfire:fire_dragon_roost", false);
        LOADED_FEATURES.put("iceandfire:ice_dragon_roost", false);
        LOADED_FEATURES.put("iceandfire:lightning_dragon_roost", false);
        LOADED_FEATURES.put("iceandfire:fire_dragon_cave", false);
        LOADED_FEATURES.put("iceandfire:ice_dragon_cave", false);
        LOADED_FEATURES.put("iceandfire:lightning_dragon_cave", false);
        LOADED_FEATURES.put("iceandfire:cyclops_cave", false);
        LOADED_FEATURES.put("iceandfire:pixie_village", false);
        LOADED_FEATURES.put("iceandfire:siren_island", false);
        LOADED_FEATURES.put("iceandfire:hydra_cave", false);
        LOADED_FEATURES.put("iceandfire:myrmex_hive_desert", false);
        LOADED_FEATURES.put("iceandfire:myrmex_hive_jungle", false);
        LOADED_FEATURES.put("iceandfire:spawn_death_worm", false);
        LOADED_FEATURES.put("iceandfire:spawn_dragon_skeleton_lightning", false);
        LOADED_FEATURES.put("iceandfire:spawn_dragon_skeleton_fire", false);
        LOADED_FEATURES.put("iceandfire:spawn_dragon_skeleton_ice", false);
        LOADED_FEATURES.put("iceandfire:spawn_hippocampus", false);
        LOADED_FEATURES.put("iceandfire:spawn_sea_serpent", false);
        LOADED_FEATURES.put("iceandfire:spawn_stymphalian_bird", false);
        LOADED_FEATURES.put("iceandfire:spawn_wandering_cyclops", false);
    }

    /**
     * Port: replaces the Forge biome modifiers (data/iceandfire/forge/biome_modifier/iaf_features.json and iaf_mob_spawns.json)
     * with Fabric biome modifications. Every biome is passed to the same selection logic as before.
     */
    public static void init() {
        BiomeModifications.create(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "iaf_features"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.all(), (selection, modification) -> addFeatures(selection.getBiomeHolder(), modification.getGenerationSettings()));
        IafMobSpawnBiomeModifier.init();
    }

    // Only a global variable because it's too bothersome to add it to the method call (alternative: method returns identifier or null)
    private static List<String> ADDED_FEATURES;

    public static void addFeatures(Holder<Biome> biome, BiomeModificationContext.GenerationSettingsContext builder) {
        ADDED_FEATURES = new ArrayList<>();

        if (safelyTestBiome(BiomeConfig.fireLilyBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_FIRE_LILY, builder, GenerationStep.Decoration.VEGETAL_DECORATION);
        }
        if (safelyTestBiome(BiomeConfig.lightningLilyBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_LIGHTNING_LILY, builder, GenerationStep.Decoration.VEGETAL_DECORATION);
        }
        if (safelyTestBiome(BiomeConfig.frostLilyBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_FROST_LILY, builder, GenerationStep.Decoration.VEGETAL_DECORATION);
        }
        if (safelyTestBiome(BiomeConfig.oreGenBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SILVER_ORE, builder, GenerationStep.Decoration.UNDERGROUND_ORES);
        }
        if (safelyTestBiome(BiomeConfig.sapphireBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SAPPHIRE_ORE, builder, GenerationStep.Decoration.UNDERGROUND_ORES);
        }


        if (safelyTestBiome(BiomeConfig.fireDragonBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_FIRE_DRAGON_ROOST, builder);
        }
        if (safelyTestBiome(BiomeConfig.lightningDragonBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_LIGHTNING_DRAGON_ROOST, builder);
        }
        if (safelyTestBiome(BiomeConfig.iceDragonBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_ICE_DRAGON_ROOST, builder);
        }


        if (safelyTestBiome(BiomeConfig.fireDragonCaveBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_FIRE_DRAGON_CAVE, builder, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        }
        if (safelyTestBiome(BiomeConfig.lightningDragonCaveBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_LIGHTNING_DRAGON_CAVE, builder, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        }
        if (safelyTestBiome(BiomeConfig.iceDragonCaveBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_ICE_DRAGON_CAVE, builder, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        }


        if (safelyTestBiome(BiomeConfig.cyclopsCaveBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_CYCLOPS_CAVE, builder);
        }
        if (safelyTestBiome(BiomeConfig.pixieBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_PIXIE_VILLAGE, builder);
        }
        if (safelyTestBiome(BiomeConfig.hydraBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_HYDRA_CAVE, builder);
        }
        if (safelyTestBiome(BiomeConfig.desertMyrmexBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_MYRMEX_HIVE_DESERT, builder);
        }
        if (safelyTestBiome(BiomeConfig.jungleMyrmexBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_MYRMEX_HIVE_JUNGLE, builder);
        }
        if (safelyTestBiome(BiomeConfig.sirenBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SIREN_ISLAND, builder);
        }
        if (safelyTestBiome(BiomeConfig.deathwormBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_DEATH_WORM, builder);
        }
        if (safelyTestBiome(BiomeConfig.wanderingCyclopsBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_WANDERING_CYCLOPS, builder);
        }

        if (safelyTestBiome(BiomeConfig.lightningDragonSkeletonBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_DRAGON_SKELETON_L, builder);
        }
        if (safelyTestBiome(BiomeConfig.fireDragonSkeletonBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_DRAGON_SKELETON_F, builder);
        }
        if (safelyTestBiome(BiomeConfig.iceDragonSkeletonBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_DRAGON_SKELETON_I, builder);
        }

        if (safelyTestBiome(BiomeConfig.hippocampusBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_HIPPOCAMPUS, builder);
        }
        if (safelyTestBiome(BiomeConfig.seaSerpentBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_SEA_SERPENT, builder);
        }
        if (safelyTestBiome(BiomeConfig.stymphalianBiomes, biome)) {
            addFeatureToBiome(IafPlacedFeatures.PLACED_SPAWN_STYMPHALIAN_BIRD, builder);
        }

        if (!ADDED_FEATURES.isEmpty()) {
            StringBuilder featureList = new StringBuilder();

            for (String feature : ADDED_FEATURES) {
                featureList.append("\n").append("\t- ").append(feature);
            }

            IceAndFire.LOGGER.debug("Added the following features to the biome [{}]: {}", biome.unwrapKey().get().identifier(), featureList);
        }

        ADDED_FEATURES.clear();
        ADDED_FEATURES = null;
    }

    private static void addFeatureToBiome(ResourceKey<PlacedFeature> feature, BiomeModificationContext.GenerationSettingsContext builder) {
        addFeatureToBiome(feature, builder, GenerationStep.Decoration.SURFACE_STRUCTURES);
    }

    private static void addFeatureToBiome(ResourceKey<PlacedFeature> featureResource, BiomeModificationContext.GenerationSettingsContext builder, GenerationStep.Decoration step) {
        String identifier = featureResource.identifier().toString();

        // Port: the placed feature is resolved by Fabric from the registry (was looked up in the biome modifier's feature list)
        try {
            builder.addFeature(step, featureResource);
            if (!LOADED_FEATURES.isEmpty()) LOADED_FEATURES.put(identifier, true);
            ADDED_FEATURES.add(identifier);
        } catch (RuntimeException e) {
            IceAndFire.LOGGER.warn("Feature [{}] could not be found", identifier);
        }
    }


    private static boolean safelyTestBiome(Map.Entry<String, SpawnBiomeData> entry, Holder<Biome> biomeHolder) {
        try {
            return BiomeConfig.test(entry, biomeHolder);
        } catch (Exception e) {
            return false;
        }
    }

}
