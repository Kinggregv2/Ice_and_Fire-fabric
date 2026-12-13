package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.datagen.IafPlacedFeatures;
import com.github.alexthe666.iceandfire.mixin.ChunkGeneratorFeaturesAccessor;
import com.github.alexthe666.iceandfire.mixin.ChunkMapExistingChunkAccessor;
import com.github.alexthe666.iceandfire.world.gen.WorldGenDragonCave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Finds dragon caves for {@code /iceandfire locate dragon_cave}. Dragon caves are features (not structures), so this
 * recomputes, per chunk, the same placement decision as {@link net.minecraft.world.level.chunk.ChunkGenerator#applyBiomeDecoration}
 * + {@link CustomBiomeFilter} + {@link WorldGenDragonCave#place} without generating anything:
 * <ul>
 *     <li>the feature random is seeded with the chunk's decoration seed and the feature's (step, index) like vanilla</li>
 *     <li>{@code rand.nextInt(generateDragonDenChance)}, the spawn distance check and the biome filter are exact</li>
 *     <li>the ocean floor height scan uses the generator's height estimate ({@code getBaseHeight}), like vanilla locate
 *     does for structures (carvers are not taken into account)</li>
 *     <li>the separation check ({@link IafWorldData#check}) depends on the order in which chunks generate: for chunks that
 *     are not generated yet it is evaluated against the currently last generated cave (i.e. assuming the player goes
 *     there next); chunks that are already generated are checked for the cave's blocks instead</li>
 * </ul>
 */
public final class DragonCaveLocator {
    public enum CaveType {
        FIRE(IafPlacedFeatures.PLACED_FIRE_DRAGON_CAVE),
        ICE(IafPlacedFeatures.PLACED_ICE_DRAGON_CAVE),
        LIGHTNING(IafPlacedFeatures.PLACED_LIGHTNING_DRAGON_CAVE);

        public final ResourceKey<PlacedFeature> placedFeature;

        CaveType(final ResourceKey<PlacedFeature> placedFeature) {
            this.placedFeature = placedFeature;
        }

        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** @param position center of the cave (where the dragon is placed) */
    public record Result(CaveType type, BlockPos position, int radius, boolean generated) {
    }

    /** Same as vanilla's structure locate limit */
    public static final int MAX_SEARCH_RADIUS_CHUNKS = 100;
    private static final int HEIGHT_SCAN_SIZE = 20;

    private record Target(CaveType type, PlacedFeature feature, WorldGenDragonCave cave, int step, int index) {
    }

    private DragonCaveLocator() { /* Nothing to do */ }

    public static @Nullable Result findNearest(final ServerLevel level, final BlockPos from, final List<CaveType> types, final int maxRadiusChunks) {
        List<Target> targets = getTargets(level, types);

        if (targets.isEmpty()) {
            return null;
        }

        // Loads the saved tracking data the same way the first generated cave would
        IafWorldData.get(level);
        BlockPos lastGenerated = IafWorldData.peekLastGenerated(IafWorldData.FeatureType.UNDERGROUND);

        ChunkPos center = ChunkPos.containing(from);
        WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(0L));
        Result best = null;
        double bestDistSqr = Double.MAX_VALUE;

        for (int ring = 0; ring <= maxRadiusChunks; ring++) {
            if (best != null) {
                double ringMinDist = Math.max(0, (ring - 1) * 16);

                if (ringMinDist * ringMinDist > bestDistSqr) {
                    break;
                }
            }

            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.abs(dx) != ring && Math.abs(dz) != ring) {
                        continue;
                    }

                    int chunkX = center.x() + dx;
                    int chunkZ = center.z() + dz;
                    double distSqr = horizontalDistSqr(from, (chunkX << 4) + 8, (chunkZ << 4) + 8);

                    if (distSqr >= bestDistSqr) {
                        continue;
                    }

                    for (Target target : targets) {
                        Result result = check(level, random, target, chunkX, chunkZ, lastGenerated);

                        if (result != null) {
                            best = result;
                            bestDistSqr = distSqr;
                            break;
                        }
                    }
                }
            }
        }

        return best;
    }

    private static List<Target> getTargets(final ServerLevel level, final List<CaveType> types) {
        Registry<PlacedFeature> registry = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
        List<FeatureSorter.StepFeatureData> steps = ((ChunkGeneratorFeaturesAccessor) level.getChunkSource().getGenerator()).iceandfire$getFeaturesPerStep().get();
        List<Target> targets = new ArrayList<>();

        for (CaveType type : types) {
            PlacedFeature feature = registry.getValue(type.placedFeature);

            if (feature == null || !(feature.feature().value() instanceof WorldGenDragonCave cave)) {
                continue;
            }

            // The feature only generates in biomes that have it, which is exactly when it is part of the generator's feature order
            for (int step = 0; step < steps.size(); step++) {
                List<PlacedFeature> features = steps.get(step).features();
                int index = -1;

                for (int i = 0; i < features.size(); i++) {
                    if (features.get(i) == feature) {
                        index = i;
                        break;
                    }
                }

                if (index != -1) {
                    targets.add(new Target(type, feature, cave, step, index));
                    break;
                }
            }
        }

        return targets;
    }

    private static @Nullable Result check(final ServerLevel level, final WorldgenRandom random, final Target target, final int chunkX, final int chunkZ, final @Nullable BlockPos lastGenerated) {
        // ChunkGenerator#applyBiomeDecoration: origin is the lowest block of the chunk
        BlockPos origin = SectionPos.of(new ChunkPos(chunkX, chunkZ), level.getMinSectionY()).origin();
        long decorationSeed = random.setDecorationSeed(level.getSeed(), origin.getX(), origin.getZ());
        random.setFeatureSeed(decorationSeed, target.index(), target.step());

        // WorldGenDragonCave#place
        if (random.nextInt(IafConfig.generateDragonDenChance) != 0 || !IafWorldRegistry.isFarEnoughFromSpawn(level, origin)) {
            return null;
        }

        // CustomBiomeFilter (placement modifier, runs before the feature but uses no randomness)
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();

        if (!hasFeature(level, generator, target.feature(), level.getBiome(origin))) {
            int surface = generator.getBaseHeight(origin.getX(), origin.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, randomState);

            if (!hasFeature(level, generator, target.feature(), level.getBiome(new BlockPos(origin.getX(), surface, origin.getZ())))) {
                return null;
            }
        }

        boolean generated = isDecorated(level, chunkX, chunkZ);

        // IafWorldData#check: only the last tracked cave matters
        if (!generated && lastGenerated != null && origin.distSqr(lastGenerated) <= IafConfig.dangerousWorldGenSeparationLimit * IafConfig.dangerousWorldGenSeparationLimit) {
            return null;
        }

        random.nextBoolean(); // isMale

        int j = 40;

        for (int k = 0; k < HEIGHT_SCAN_SIZE; ++k) {
            for (int l = 0; l < HEIGHT_SCAN_SIZE; ++l) {
                j = Math.min(j, generator.getBaseHeight(origin.getX() + k, origin.getZ() + l, Heightmap.Types.OCEAN_FLOOR_WG, level, randomState));
            }
        }

        j -= 20;
        j -= random.nextInt(30);

        if (j < level.getMinY() + 20) {
            return null;
        }

        BlockPos position = new BlockPos((chunkX << 4) + 8, j, (chunkZ << 4) + 8);
        int dragonAge = 75 + random.nextInt(50);
        int radius = (int) (dragonAge * 0.2F) + random.nextInt(4);

        if (generated && !hasCaveBlocks(level, target.cave(), position, radius)) {
            // Already generated, but the cave was not placed (e.g. too close to another one)
            return null;
        }

        return new Result(target.type(), position, radius, generated);
    }

    private static boolean hasFeature(final ServerLevel level, final ChunkGenerator generator, final PlacedFeature feature, final Holder<Biome> biome) {
        return generator.getBiomeGenerationSettings(biome).hasFeature(feature);
    }

    /** Whether the chunk already went through feature placement (loaded, or saved as a full chunk) */
    private static boolean isDecorated(final ServerLevel level, final int chunkX, final int chunkZ) {
        if (level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FEATURES, false) != null) {
            return true;
        }

        return ((ChunkMapExistingChunkAccessor) level.getChunkSource().chunkMap).iceandfire$isExistingChunkFull(new ChunkPos(chunkX, chunkZ));
    }

    /** Looks for the cave's shell blocks around the center (only used for chunks that are already generated) */
    private static boolean hasCaveBlocks(final ServerLevel level, final WorldGenDragonCave cave, final BlockPos center, int radius) {
        ChunkAccess chunk = level.getChunk(center.getX() >> 4, center.getZ() >> 4, ChunkStatus.FEATURES, true);

        if (chunk == null) {
            return false;
        }

        Block palette1 = cave.PALETTE_BLOCK1.getBlock();
        Block palette2 = cave.PALETTE_BLOCK2.getBlock();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minY = Math.max(level.getMinY(), center.getY() - radius - 4);
        int maxY = Math.min(level.getMaxY(), center.getY() + radius + 4);

        for (int dx = -6; dx <= 6; dx += 3) {
            for (int dz = -6; dz <= 6; dz += 3) {
                for (int y = minY; y <= maxY; y++) {
                    pos.set(center.getX() + dx, y, center.getZ() + dz);
                    Block block = chunk.getBlockState(pos).getBlock();

                    if (block == palette1 || block == palette2) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static double horizontalDistSqr(final BlockPos from, final int x, final int z) {
        double dx = x - from.getX();
        double dz = z - from.getZ();
        return dx * dx + dz * dz;
    }
}
