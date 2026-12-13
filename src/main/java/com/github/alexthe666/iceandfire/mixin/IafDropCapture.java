package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Port: Forge's Entity#captureDrops. While a LivingEntity runs dropAllDeathLoot, the item entities it spawns are
 * collected here instead of being added to the level, so the LivingDropsEvent listeners can change them.
 */
public interface IafDropCapture {
    @Nullable List<ItemEntity> iceandfire$getCapturedDrops();
}
