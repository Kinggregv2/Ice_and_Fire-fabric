package com.github.alexthe666.iceandfire.event;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.ClientProxy;
import com.github.alexthe666.iceandfire.client.IafKeybindRegistry;
import com.github.alexthe666.iceandfire.client.gui.IceAndFireMainMenu;
import com.github.alexthe666.iceandfire.client.particle.CockatriceBeamRender;
import com.github.alexthe666.iceandfire.client.render.entity.RenderChain;
import com.github.alexthe666.iceandfire.client.render.tile.RenderFrozenState;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.entity.util.ICustomMoveController;
import com.github.alexthe666.iceandfire.enums.EnumParticles;
import com.github.alexthe666.iceandfire.message.MessageDragonControl;
import com.github.alexthe666.iceandfire.pathfinding.raycoms.WorldEventContext;
import com.github.alexthe666.iceandfire.client.render.compat.MultiBufferSource;
import com.github.alexthe666.iceandfire.client.render.compat.SubmitBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Random;

/**
 * Port: the Forge client event handlers. Fabric API events where they exist, otherwise client mixins
 * (com.github.alexthe666.iceandfire.mixin.client) call the static entry points below.
 */
public class ClientEvents {

    // Port: post effects are identified by their post_effect id (assets/iceandfire/post_effect/siren.json)
    private static final Identifier SIREN_SHADER = Identifier.fromNamespaceAndPath("iceandfire", "siren");
    public static final ClientEvents INSTANCE = new ClientEvents();

    public static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(WorldEventContext.INSTANCE::renderWorldLastEvent);
    }

    private final Random rand = new Random();

    public static boolean shouldCancelRender(LivingEntity living) {
        if (living.getVehicle() != null && living.getVehicle() instanceof EntityDragonBase) {
            return ClientProxy.currentDragonRiders.contains(living.getUUID()) || living == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson();
        }
        return false;
    }

    /**
     * ViewportEvent.ComputeCameraAngles, called from CameraMixin after the camera was positioned.
     */
    public void onCameraSetup(CameraMove event) {
        Player player = Minecraft.getInstance().player;
        if (player.getVehicle() != null) {
            if (player.getVehicle() instanceof EntityDragonBase) {
                int currentView = IceAndFire.PROXY.getDragon3rdPersonView();
                float scale = ((EntityDragonBase) player.getVehicle()).getRenderSize() / 3;
                if (Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK ||
                        Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
                    if (currentView == 1) {
                        event.iceandfire$move(-event.iceandfire$getMaxZoom(scale * 1.2F), 0F, 0);
                    } else if (currentView == 2) {
                        event.iceandfire$move(-event.iceandfire$getMaxZoom(scale * 3F), 0F, 0);
                    } else if (currentView == 3) {
                        event.iceandfire$move(-event.iceandfire$getMaxZoom(scale * 5F), 0F, 0);
                    }
                }
            }
        }
    }

    /**
     * LivingEvent.LivingTickEvent, called from LivingEntityClientTickMixin (client level only).
     */
    public void onLivingUpdate(LivingEntity eventEntity) {
        Minecraft mc = Minecraft.getInstance();
        if (eventEntity instanceof ICustomMoveController) {
            Entity entity = eventEntity;
            ICustomMoveController moveController = ((Entity & ICustomMoveController) eventEntity);
            if (entity.getVehicle() != null && entity.getVehicle() == mc.player) {
                byte previousState = moveController.getControlState();
                moveController.dismount(mc.options.keyShift.isDown());
                byte controlState = moveController.getControlState();
                if (controlState != previousState) {
                    IceAndFire.sendMSGToServer(new MessageDragonControl(entity.getId(), controlState, entity.getX(), entity.getY(), entity.getZ()));
                }
            }
        }
        if (eventEntity instanceof Player player) {
            if (player.level().isClientSide()) {

                if (player.getVehicle() instanceof ICustomMoveController) {
                    Entity entity = player.getVehicle();
                    ICustomMoveController moveController = ((Entity & ICustomMoveController) player.getVehicle());
                    byte previousState = moveController.getControlState();
                    moveController.up(mc.options.keyJump.isDown());
                    moveController.down(IafKeybindRegistry.dragon_down.isDown());
                    moveController.attack(IafKeybindRegistry.dragon_strike.isDown());
                    moveController.dismount(mc.options.keyShift.isDown());
                    moveController.strike(IafKeybindRegistry.dragon_fireAttack.isDown());
                    byte controlState = moveController.getControlState();
                    if (controlState != previousState) {
                        IceAndFire.sendMSGToServer(new MessageDragonControl(entity.getId(), controlState, entity.getX(), entity.getY(), entity.getZ()));
                    }
                }
            }
            if (player.level().isClientSide() && IafKeybindRegistry.dragon_change_view.isDown()) {
                int currentView = IceAndFire.PROXY.getDragon3rdPersonView();
                if (currentView + 1 > 3) {
                    currentView = 0;
                } else {
                    currentView++;
                }
                IceAndFire.PROXY.setDragon3rdPersonView(currentView);
            }

            if (player.level().isClientSide()) {
                // Port: the post effect is part of the local player's active post effects
                List<Identifier> renderer = player instanceof LocalPlayer localPlayer ? localPlayer.getActivePostEffects() : null;
                if (renderer == null) {
                    return;
                }

                EntityDataProvider.getCapability(player).ifPresent(data -> {
                    if (IafConfig.sirenShader && data.sirenData.charmedBy == null && !renderer.isEmpty()) {
                        if (renderer.contains(SIREN_SHADER))
                            renderer.remove(SIREN_SHADER);
                    }

                    if (data.sirenData.charmedBy == null) {
                        return;
                    }

                    if (IafConfig.sirenShader && !data.sirenData.isCharmed && !renderer.isEmpty() && renderer.contains(SIREN_SHADER)) {
                        renderer.remove(SIREN_SHADER);
                    }

                if (data.sirenData.isCharmed) {
                    if (player.level().isClientSide() && rand.nextInt(40) == 0) {
                        IceAndFire.PROXY.spawnParticle(EnumParticles.Siren_Appearance, player.getX(), player.getY(), player.getZ(), data.sirenData.charmedBy.getHairColor(), 0, 0);
                    }

                        if (IafConfig.sirenShader && renderer.isEmpty()) {
                            renderer.add(SIREN_SHADER);
                        }

                    }
                });
            }
        }
    }

    /**
     * RenderLivingEvent.Pre, called from EntityRenderDispatcherMixin. Returns true to cancel.
     */
    public boolean onPreRenderLiving(LivingEntity entity) {
        return shouldCancelRender(entity);
    }

    /**
     * RenderLivingEvent.Post, called from EntityRenderDispatcherMixin with the pose stack translated to the entity
     * (rendering is deferred, so the geometry is recorded and submitted here).
     */
    public void onPostRenderLiving(LivingEntity entity, float partialTick, PoseStack basePoseStack, SubmitNodeCollector collector, CameraRenderState camera, int packedLight) {
        SubmitBufferSource buffer = new SubmitBufferSource();
        PoseStack poseStack = new PoseStack();
        MultiBufferSource bufferSource = buffer;

        EntityDataProvider.getCapability(entity).ifPresent(data -> {
            for (LivingEntity target : data.miscData.getTargetedByScepter()) {
                CockatriceBeamRender.render(entity, target, poseStack, bufferSource, partialTick);
            }

            if (data.frozenData.isFrozen) {
                RenderFrozenState.render(entity, poseStack, bufferSource, packedLight, data.frozenData.frozenTicks);
            }

            RenderChain.render(entity, partialTick, poseStack, bufferSource, packedLight, data.chainData.getChainedTo());
        });
        buffer.flush(collector, basePoseStack, camera);
    }

    /**
     * ScreenEvent.Opening, called from GuiSetScreenMixin. Returns the screen to open.
     */
    public @Nullable Screen onGuiOpened(@Nullable Screen screen) {
        if (IafConfig.customMainMenu && screen instanceof TitleScreen && !(screen instanceof IceAndFireMainMenu)) {
            return new IceAndFireMainMenu();
        }
        return screen;
    }

    // TODO: add this to client side config
    public final boolean AUTO_ADAPT_3RD_PERSON = true;

    /**
     * EntityMountEvent, called from EntityClientMountMixin (client level only).
     */
    public void onEntityMount(Entity entityMounting, Entity entityBeingMounted, boolean isDismounting) {
        if (entityBeingMounted instanceof EntityDragonBase dragon && entityMounting.level().isClientSide() && entityMounting == Minecraft.getInstance().player) {
            if (dragon.isTame() && dragon.isOwnedBy(Minecraft.getInstance().player)) {
                if (AUTO_ADAPT_3RD_PERSON) {
                    // Auto adjust 3rd person camera's according to dragon's size
                    IceAndFire.PROXY.setDragon3rdPersonView(2);
                }
                if (IafConfig.dragonAuto3rdPerson) {
                    if (isDismounting) {
                        Minecraft.getInstance().options.setCameraType(CameraType.values()[IceAndFire.PROXY.getPreviousViewType()]);
                    } else {
                        IceAndFire.PROXY.setPreviousViewType(Minecraft.getInstance().options.getCameraType().ordinal());
                        Minecraft.getInstance().options.setCameraType(CameraType.values()[1]);
                    }
                }
            }
        }
    }

    /**
     * Port: the part of Forge's ViewportEvent.ComputeCameraAngles used here (camera + Camera#getMaxZoom/move).
     */
    public interface CameraMove {
        float iceandfire$getMaxZoom(float distance);

        void iceandfire$move(float forwards, float up, float right);
    }
}
