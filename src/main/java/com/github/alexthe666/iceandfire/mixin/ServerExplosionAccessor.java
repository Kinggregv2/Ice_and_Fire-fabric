package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/** Port: lets BlockLaunchExplosion run the two halves of the 1.20 Explosion#explode() it relied on. */
@Mixin(ServerExplosion.class)
public interface ServerExplosionAccessor {
    @Invoker("calculateExplodedPositions")
    List<BlockPos> iceandfire$calculateExplodedPositions();

    @Invoker("hurtEntities")
    void iceandfire$hurtEntities();
}
