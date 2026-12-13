package com.github.alexthe666.iceandfire.client.render.entity;

import com.github.alexthe666.iceandfire.client.model.ModelDeathWorm;
import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.github.alexthe666.iceandfire.client.render.compat.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;


public class RenderDeathWorm extends MobRenderer<EntityDeathWorm, ModelDeathWorm> {
    public static final Identifier TEXTURE_RED = Identifier.parse("iceandfire:textures/models/deathworm/deathworm_red.png");
    public static final Identifier TEXTURE_WHITE = Identifier.parse("iceandfire:textures/models/deathworm/deathworm_white.png");
    public static final Identifier TEXTURE_YELLOW = Identifier.parse("iceandfire:textures/models/deathworm/deathworm_yellow.png");

    public RenderDeathWorm(EntityRendererProvider.Context context) {
        super(context, new ModelDeathWorm(), 0);
    }

    @Override
    protected void scale(EntityDeathWorm entity, PoseStack matrixStackIn, float partialTickTime) {
        // Port: the death worm's own scale is getAgeScale() (LivingEntity#getScale is final in 26.3)
        this.shadowRadius = entity.getAgeScale() / 3;
        matrixStackIn.scale(entity.getAgeScale(), entity.getAgeScale(), entity.getAgeScale());
    }


    @Override
    protected int getBlockLightLevel(EntityDeathWorm entityIn, @NotNull BlockPos partialTicks) {
        return entityIn.isOnFire() ? 15 : entityIn.getWormBrightness(false);
    }

    @Override
    protected int getSkyLightLevel(EntityDeathWorm entity, @NotNull BlockPos pos) {
        return entity.getWormBrightness(true);
    }

    @Nullable
    @Override
    public Identifier getTextureLocation(EntityDeathWorm entity) {
        return entity.getVariant() == 2 ? TEXTURE_WHITE : entity.getVariant() == 1 ? TEXTURE_RED : TEXTURE_YELLOW;
    }

    // Port: replaces Entity#noCulling = true of the death worm
    @Override
    protected boolean affectedByCulling(EntityDeathWorm entity) {
        return false;
    }
}
