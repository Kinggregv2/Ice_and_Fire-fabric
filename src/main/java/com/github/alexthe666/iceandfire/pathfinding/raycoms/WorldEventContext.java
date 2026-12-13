package com.github.alexthe666.iceandfire.pathfinding.raycoms;

import com.github.alexthe666.iceandfire.client.render.pathfinding.PathfindingDebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/*
 * Port: Forge RenderLevelStageEvent -> Fabric LevelRenderEvents.COLLECT_SUBMITS. Register with
 * LevelRenderEvents.COLLECT_SUBMITS.register(WorldEventContext.INSTANCE::renderWorldLastEvent).
 * Rendering is deferred in 26.3: there is no MultiBufferSource any more, geometry is submitted to the
 * SubmitNodeCollector (see WorldRenderMacros), so the bufferSource field became submitNodeCollector and the
 * explicit endBatch() calls are gone.
 */
public class WorldEventContext {
    public static final WorldEventContext INSTANCE = new WorldEventContext();

    private WorldEventContext()
    {
        // singleton
    }

    // Port: was MultiBufferSource.BufferSource bufferSource
    public SubmitNodeCollector submitNodeCollector;
    public PoseStack poseStack;
    public float partialTicks;
    public ClientLevel clientLevel;
    public LocalPlayer clientPlayer;
    public ItemStack mainHandItem;


    /**
     * In chunks
     */
    int clientRenderDist;

    public void renderWorldLastEvent(final LevelRenderContext event)
    {
        submitNodeCollector = event.submitNodeCollector();
        poseStack = event.poseStack();
        partialTicks = event.levelState().worldPartialTicks;
        clientLevel = Minecraft.getInstance().level;
        clientPlayer = Minecraft.getInstance().player;
        if (clientLevel == null || clientPlayer == null)
        {
            return;
        }
        mainHandItem = clientPlayer.getMainHandItem();
        clientRenderDist = Minecraft.getInstance().options.renderDistance().get();

        final Vec3 cameraPos = event.levelState().cameraRenderState.pos;
        poseStack.pushPose();
        poseStack.translate(-cameraPos.x(), -cameraPos.y(), -cameraPos.z());

        // Port: was only done in the AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS stage, COLLECT_SUBMITS is called once per frame
        PathfindingDebugRenderer.render(this);

        poseStack.popPose();
    }

}
