package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.compat.forge.DeferredRegister;
import com.github.alexthe666.iceandfire.compat.forge.RegistryObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

public class IafPlacementFilterRegistry {
    // Port: PlacementModifierType was replaced by the MapCodec itself (registry worldgen/placement_modifier_type)
    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> PLACEMENT_MODIFIER_TYPES = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, IceAndFire.MODID);

    public static RegistryObject<MapCodec<CustomBiomeFilter>> CUSTOM_BIOME_FILTER = PLACEMENT_MODIFIER_TYPES.register("biome_extended", () -> CustomBiomeFilter.CODEC);
}
