package com.github.alexthe666.iceandfire.block;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class BlockBurntTorchWall extends WallTorchBlock implements IDreadBlock {

    public BlockBurntTorchWall() {
        super(
            // Port: the particle type comes first and must be a SimpleParticleType (DustParticleOptions.REDSTONE before; animateTick is overridden so it is never used)
            ParticleTypes.FLAME,
            RegistrationContext.blockProps()
                    .mapColor(MapColor.WOOD)
                    .ignitedByLava()
                    .lightLevel((state) -> 0)
                    .sound(SoundType.WOOD).noOcclusion().dynamicShape()
                    // Port: lootFrom(BURNT_TORCH); 1.20 WallTorchBlock also used the standing torch name
                    .overrideLootTable(IafBlockRegistry.BURNT_TORCH.get().getLootTable())
                    .overrideDescription(IafBlockRegistry.BURNT_TORCH.get().getDescriptionId())
                    .noCollision()
        );
    }

    @Override
    public void animateTick(@NotNull BlockState stateIn, @NotNull Level worldIn, @NotNull BlockPos pos, @NotNull RandomSource rand) {

    }
}