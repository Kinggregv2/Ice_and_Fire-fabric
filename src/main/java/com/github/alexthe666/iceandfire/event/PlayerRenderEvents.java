package com.github.alexthe666.iceandfire.event;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.github.alexthe666.iceandfire.client.render.compat.SubmitBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/**
 * Port: RenderPlayerEvent.Pre is called from EntityRenderDispatcherMixin with the pose stack at the player.
 */
public class PlayerRenderEvents {
    public static final PlayerRenderEvents INSTANCE = new PlayerRenderEvents();

    public static void register() {
        // Port: hooked by EntityRenderDispatcherMixin, nothing to register
    }

    public Identifier redTex = Identifier.fromNamespaceAndPath("iceandfire", "textures/models/misc/cape_fire.png");
    public Identifier redElytraTex = Identifier.fromNamespaceAndPath("iceandfire", "textures/models/misc/elytra_fire.png");
    public Identifier blueTex = Identifier.fromNamespaceAndPath("iceandfire", "textures/models/misc/cape_ice.png");
    public Identifier blueElytraTex = Identifier.fromNamespaceAndPath("iceandfire", "textures/models/misc/elytra_ice.png");
    public Identifier betaTex = Identifier.fromNamespaceAndPath("iceandfire", "textures/models/misc/cape_beta.png");
    public Identifier betaElytraTex = Identifier.fromNamespaceAndPath("iceandfire", "textures/models/misc/elytra_beta.png");

    public UUID[] redcapes = new UUID[]{
            /* zeklo */UUID.fromString("59efccaf-902d-45da-928a-5a549b9fd5e0"),
            /* Alexthe666 */UUID.fromString("71363abe-fd03-49c9-940d-aae8b8209b7c")
    };
    public UUID[] bluecapes = new UUID[]{
            /* Raptorfarian */UUID.fromString("0ed918c8-d612-4360-b711-cd415671356f"),
            /*Zyranna*/        UUID.fromString("5d43896a-06a0-49fb-95c5-38485c63667f")};
    public UUID[] betatesters = new UUID[]{
    };

    public void playerRender(Player eventEntity, float partialTick, PoseStack basePoseStack, SubmitNodeCollector collector, CameraRenderState camera, int packedLight) {
        SubmitBufferSource buffer = new SubmitBufferSource();
        PoseStack eventPoseStack = new PoseStack();
        //TODO
        /*
        if (event.getEntityLiving() instanceof AbstractClientPlayerEntity) {
                NetworkPlayerInfo info = ((AbstractClientPlayerEntity)event.getEntityLiving()).getPlayerInfo();
            if (info != null) {
                Map<Type, Identifier> textureMap = info.playerTextures;
                if (textureMap != null) {
                    if (hasBetaCape(event.getEntityLiving().getUniqueID())) {
                        textureMap.put(Type.CAPE, betaTex);
                        textureMap.put(Type.ELYTRA, betaElytraTex);
                    }
                    if (hasRedCape(event.getEntityLiving().getUniqueID())) {
                        textureMap.put(Type.CAPE, redTex);
                        textureMap.put(Type.ELYTRA, redElytraTex);
                    }
                    if (hasBlueCape(event.getEntityLiving().getUniqueID())) {
                        textureMap.put(Type.CAPE, blueTex);
                        textureMap.put(Type.ELYTRA, blueElytraTex);
                    }
                }
            }
        }*/
        if (eventEntity.getUUID().equals(ServerEvents.ALEX_UUID)) {
            eventPoseStack.pushPose();
            float f2 = ((float) eventEntity.tickCount - 1 + partialTick);
            float f3 = Mth.sin(f2 / 10.0F) * 0.1F + 0.1F;
            eventPoseStack.translate((float) 0, eventEntity.getBbHeight() * 1.25F, (float) 0);
            float f4 = (f2 / 20.0F) * (180F / (float) Math.PI);
            eventPoseStack.rotate(Axis.YP.rotationDegrees(f4));
            eventPoseStack.pushPose();
            buffer.renderItem(Minecraft.getInstance().player, new ItemStack(IafItemRegistry.WEEZER_BLUE_ALBUM.get()), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, eventPoseStack, eventEntity.level(), 0);
            eventPoseStack.popPose();
            eventPoseStack.popPose();

        }
        buffer.flush(collector, basePoseStack, camera);
    }

    private boolean hasRedCape(UUID uniqueID) {
        for (UUID uuid1 : redcapes) {
            if (uniqueID.equals(uuid1)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasBlueCape(UUID uniqueID) {
        for (UUID uuid1 : bluecapes) {
            if (uniqueID.equals(uuid1)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasBetaCape(UUID uniqueID) {
        for (UUID uuid1 : betatesters) {
            if (uniqueID.equals(uuid1)) {
                return true;
            }
        }
        return false;
    }
}
