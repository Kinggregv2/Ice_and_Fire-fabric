package com.github.alexthe666.iceandfire.client.render.tile;

import com.github.alexthe666.iceandfire.entity.tile.TileEntityGhostChest;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.NotNull;

import static com.github.alexthe666.iceandfire.client.IafClientSetup.*;
import static net.minecraft.client.renderer.Sheets.CHEST_SHEET;

/**
 * Port: the 26.3 ChestRenderer picks its sprite from a fixed material enum, so the ghost chest sprites are chosen here
 * (same atlas and textures as the 1.20.1 getMaterial override) and the vanilla submit code is repeated.
 */
public class RenderGhostChest extends ChestRenderer<TileEntityGhostChest> {

    private static final SpriteId GHOST_CHEST = new SpriteId(CHEST_SHEET, GHOST_CHEST_LOCATION);
    private static final SpriteId GHOST_CHEST_LEFT = new SpriteId(CHEST_SHEET, GHOST_CHEST_LEFT_LOCATION);
    private static final SpriteId GHOST_CHEST_RIGHT = new SpriteId(CHEST_SHEET, GHOST_CHEST_RIGHT_LOCATION);
    private final SpriteGetter sprites;
    private final ChestModel singleModel;
    private final ChestModel leftModel;
    private final ChestModel rightModel;

    public RenderGhostChest(BlockEntityRendererProvider.Context context) {
        super(context);
        this.sprites = context.sprites();
        this.singleModel = new ChestModel(context.bakeLayer(LAYERS.select(ChestType.SINGLE)));
        this.leftModel = new ChestModel(context.bakeLayer(LAYERS.select(ChestType.LEFT)));
        this.rightModel = new ChestModel(context.bakeLayer(LAYERS.select(ChestType.RIGHT)));
    }

    private static SpriteId getChestMaterial(ChestType chestType, SpriteId doubleMaterial, SpriteId leftMaterial, SpriteId rightMaterial) {
        switch (chestType) {
            case LEFT:
                return leftMaterial;
            case RIGHT:
                return rightMaterial;
            case SINGLE:
            default:
                return doubleMaterial;
        }
    }

    protected @NotNull SpriteId getMaterial(@NotNull ChestType chestType) {

        return getChestMaterial(chestType, GHOST_CHEST, GHOST_CHEST_LEFT, GHOST_CHEST_RIGHT);
    }

    @Override
    public void submit(final ChestRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(modelTransformation(state.facing));
        float open = state.open;
        open = 1.0F - open;
        open = 1.0F - open * open * open;
        SpriteId spriteId = this.getMaterial(state.type);
        ChestModel model = state.type == ChestType.LEFT ? this.leftModel : state.type == ChestType.RIGHT ? this.rightModel : this.singleModel;
        submitNodeCollector.submitModel(model, open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, spriteId, this.sprites, 0);
        if (state.breakProgress != null) {
            submitNodeCollector.order(1)
                .submitCrumblingOverlay(model, open, poseStack, spriteId.renderType(model.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }

        poseStack.popPose();
    }
}
