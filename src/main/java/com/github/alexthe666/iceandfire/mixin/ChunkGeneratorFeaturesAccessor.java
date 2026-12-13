package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.function.Supplier;

/** Read access to the per step feature order, used by the dragon cave locate command to recompute the feature seeds. */
@Mixin(ChunkGenerator.class)
public interface ChunkGeneratorFeaturesAccessor {
    @Accessor("featuresPerStep")
    Supplier<List<FeatureSorter.StepFeatureData>> iceandfire$getFeaturesPerStep();
}
