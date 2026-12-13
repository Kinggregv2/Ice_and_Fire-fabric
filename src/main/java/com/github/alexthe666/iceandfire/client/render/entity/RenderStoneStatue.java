package com.github.alexthe666.iceandfire.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.github.alexthe666.iceandfire.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.model.ICustomStatueModel;
import com.github.alexthe666.iceandfire.client.model.ModelHydraBody;
import com.github.alexthe666.iceandfire.client.model.ModelStonePlayer;
import com.github.alexthe666.iceandfire.client.render.IafRenderType;
import com.github.alexthe666.iceandfire.client.render.entity.layer.LayerHydraHead;
import com.github.alexthe666.iceandfire.entity.EntityHydra;
import com.github.alexthe666.iceandfire.entity.EntityStoneStatue;
import com.github.alexthe666.iceandfire.entity.EntityTroll;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.github.alexthe666.iceandfire.client.render.compat.EntityModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import com.github.alexthe666.iceandfire.client.render.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.github.alexthe666.iceandfire.client.render.compat.EntityRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.github.alexthe666.iceandfire.client.render.compat.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class RenderStoneStatue extends EntityRenderer<EntityStoneStatue> {

    protected static final Identifier[] DESTROY_STAGES = new Identifier[]{Identifier.parse("textures/block/destroy_stage_0.png"), Identifier.parse("textures/block/destroy_stage_1.png"), Identifier.parse("textures/block/destroy_stage_2.png"), Identifier.parse("textures/block/destroy_stage_3.png"), Identifier.parse("textures/block/destroy_stage_4.png"), Identifier.parse("textures/block/destroy_stage_5.png"), Identifier.parse("textures/block/destroy_stage_6.png"), Identifier.parse("textures/block/destroy_stage_7.png"), Identifier.parse("textures/block/destroy_stage_8.png"), Identifier.parse("textures/block/destroy_stage_9.png")};
    private final Map<String, Object> modelMap = new HashMap();
    private final Map<String, Entity> hollowEntityMap = new HashMap();
    private final EntityRendererProvider.Context context;

    public RenderStoneStatue(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
    }

    @Override
    public @NotNull Identifier getTextureLocation(@NotNull EntityStoneStatue entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    protected void preRenderCallback(EntityStoneStatue entity, PoseStack matrixStackIn, float partialTickTime) {
        float scale = entity.getAgeScale() < 0.01F ? 1F : entity.getAgeScale(); // Port: the statue size is getAgeScale (getScale is the 26.3 scale attribute)
        matrixStackIn.scale(scale, scale, scale);
    }

    @Override
    public void render(EntityStoneStatue entityIn, float entityYaw, float partialTicks, @NotNull PoseStack matrixStackIn, @NotNull MultiBufferSource bufferIn, int packedLightIn) {
        // Port: the statue model is either an Ice and Fire (entity based) model or a 26.3 vanilla (render state based) model
        Object model = new PigModel(context.bakeLayer(ModelLayers.PIG));

        // Port: 26.3 EntityRenderDispatcher#renderers is private, the renderer is looked up with the hollow entity, so
        // the hollow entity is built first (same result, the renderers map is keyed by entity type)
        Entity fakeEntity = null;
        if (this.hollowEntityMap.get(entityIn.getTrappedEntityTypeString()) == null) {
            Entity build = entityIn.getTrappedEntityType().create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
            if (build != null) {
                try {
                    build.load(TagValueInput.create(ProblemReporter.DISCARDING, entityIn.registryAccess(), entityIn.getTrappedTag()));
                } catch (Exception e) {
                    IceAndFire.LOGGER.warn("Mob " + entityIn.getTrappedEntityTypeString() + " could not build statue NBT");
                }
                fakeEntity = this.hollowEntityMap.putIfAbsent(entityIn.getTrappedEntityTypeString(), build);
            }
        } else {
            fakeEntity = this.hollowEntityMap.get(entityIn.getTrappedEntityTypeString());
        }

        net.minecraft.client.renderer.entity.EntityRenderer renderer = null;
        // Get the correct model
        if (modelMap.get(entityIn.getTrappedEntityTypeString()) != null) {
            model = modelMap.get(entityIn.getTrappedEntityTypeString());
        } else {
            Entity rendererLookup = fakeEntity != null ? fakeEntity : this.hollowEntityMap.get(entityIn.getTrappedEntityTypeString());
            renderer = rendererLookup != null ? Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(rendererLookup) : null;

            if (renderer instanceof RenderLayerParent) {
                model = ((RenderLayerParent<?, ?>) renderer).getModel();
            } else if (renderer instanceof net.minecraft.client.renderer.entity.RenderLayerParent) {
                model = ((net.minecraft.client.renderer.entity.RenderLayerParent<?, ?>) renderer).getModel();
            } else if (entityIn.getTrappedEntityType() == net.minecraft.world.entity.EntityTypes.PLAYER) {
                model = new ModelStonePlayer(context.bakeLayer(ModelLayers.PLAYER));
            }
            modelMap.put(entityIn.getTrappedEntityTypeString(), model);
        }
        if (model == null)
            return;

        RenderType tex = IafRenderType.getStoneMobRenderType(200, 200);
        if (fakeEntity instanceof EntityTroll) {
            tex = RenderTypes.entityCutoutCull(((EntityTroll) fakeEntity).getTrollType().TEXTURE_STONE);
        }

        VertexConsumer ivertexbuilder = bufferIn.getBuffer(tex);


        matrixStackIn.pushPose();
        float yaw = entityIn.yRotO + (entityIn.getYRot() - entityIn.yRotO) * partialTicks;
        boolean shouldSit = entityIn.isPassenger() && (entityIn.getVehicle() != null && true /* Port: Forge Entity#shouldRiderSit, default true */);
        if (model instanceof EntityModel entityModel) {
            entityModel.young = entityIn.isBaby();
            entityModel.riding = shouldSit;
            entityModel.attackTime = entityIn.getSwingAnimation(partialTicks);
        }
        if (model instanceof AdvancedEntityModel) {
            ((AdvancedEntityModel) model).resetToDefaultPose();
        } else if (fakeEntity != null) {
            if (model instanceof EntityModel entityModel) {
                entityModel.setupAnim(fakeEntity, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F);
            } else if (model instanceof Model vanillaModel) {
                // Port: vanilla models are render state based: build the state of the hollow entity with the same
                // animation inputs as the 1.20.1 setupAnim(fakeEntity, 0, 0, -0.1, 0, 0) call
                net.minecraft.client.renderer.entity.EntityRenderer fakeRenderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(fakeEntity);
                net.minecraft.client.renderer.entity.state.EntityRenderState state = fakeRenderer.createRenderState(fakeEntity, partialTicks);
                state.ageInTicks = -0.1F;
                if (state instanceof LivingEntityRenderState livingState) {
                    livingState.walkAnimationPos = 0.0F;
                    livingState.walkAnimationSpeed = 0.0F;
                    livingState.yRot = 0.0F;
                    livingState.xRot = 0.0F;
                    livingState.isBaby = entityIn.isBaby();
                }
                try {
                    vanillaModel.setupAnim(state);
                } catch (ClassCastException e) {
                    vanillaModel.resetPose();
                }
            }
        }
        preRenderCallback(entityIn, matrixStackIn, partialTicks);
        matrixStackIn.translate(0, 1.5F, 0);
        matrixStackIn.rotate(Axis.XP.rotationDegrees(180.0F));
        matrixStackIn.rotate(Axis.YP.rotationDegrees(yaw));
        if (model instanceof ICustomStatueModel && fakeEntity != null) {
            ((ICustomStatueModel) model).renderStatue(matrixStackIn, ivertexbuilder, packedLightIn, fakeEntity);
            if (model instanceof ModelHydraBody && fakeEntity instanceof EntityHydra) {
                LayerHydraHead.renderHydraHeads((ModelHydraBody) model, true, matrixStackIn, bufferIn, packedLightIn, (EntityHydra) fakeEntity, 0, 0, partialTicks, 0, 0, 0);
            }
        } else {
            renderModel(model, matrixStackIn, ivertexbuilder, packedLightIn);
        }

        matrixStackIn.popPose();

        if (entityIn.getCrackAmount() >= 1) {
            int i = Mth.clamp(entityIn.getCrackAmount() - 1, 0, DESTROY_STAGES.length - 1);
            RenderType crackTex = IafRenderType.getStoneCrackRenderType(DESTROY_STAGES[i]);
            VertexConsumer ivertexbuilder2 = bufferIn.getBuffer(crackTex);
            matrixStackIn.pushPose();
            matrixStackIn.pushPose();
            preRenderCallback(entityIn, matrixStackIn, partialTicks);
            matrixStackIn.translate(0, 1.5F, 0);
            matrixStackIn.rotate(Axis.XP.rotationDegrees(180.0F));
            matrixStackIn.rotate(Axis.YP.rotationDegrees(yaw));
            if (model instanceof ICustomStatueModel) {
                ((ICustomStatueModel) model).renderStatue(matrixStackIn, ivertexbuilder2, packedLightIn, fakeEntity);
            } else {
                renderModel(model, matrixStackIn, ivertexbuilder2, packedLightIn);
            }
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
        //super.render(entityIn, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }

    private static void renderModel(Object model, PoseStack matrixStackIn, VertexConsumer buffer, int packedLightIn) {
        if (model instanceof EntityModel entityModel) {
            entityModel.renderToBuffer(matrixStackIn, buffer, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        } else if (model instanceof Model vanillaModel) {
            vanillaModel.renderToBuffer(matrixStackIn, buffer, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}
