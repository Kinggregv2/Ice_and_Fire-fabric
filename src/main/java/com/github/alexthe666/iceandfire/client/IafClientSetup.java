package com.github.alexthe666.iceandfire.client;


import com.github.alexthe666.iceandfire.citadel.client.model.TabulaModel;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.gui.IafGuiRegistry;
import com.github.alexthe666.iceandfire.client.model.*;
import com.github.alexthe666.iceandfire.client.model.animator.FireDragonTabulaModelAnimator;
import com.github.alexthe666.iceandfire.client.model.animator.IceDragonTabulaModelAnimator;
import com.github.alexthe666.iceandfire.client.model.animator.LightningTabulaDragonAnimator;
import com.github.alexthe666.iceandfire.client.model.animator.SeaSerpentTabulaModelAnimator;
import com.github.alexthe666.iceandfire.client.model.armor.*;
import com.github.alexthe666.iceandfire.client.model.util.*;
import com.github.alexthe666.iceandfire.client.particle.IafCustomParticle;
import com.github.alexthe666.iceandfire.client.render.IafArmorRenderer;
import com.github.alexthe666.iceandfire.client.render.IafRenderType;
import com.github.alexthe666.iceandfire.client.render.compat.IafSpecialItemRenderer;
import com.github.alexthe666.iceandfire.client.render.entity.*;
import com.github.alexthe666.iceandfire.client.render.tile.*;
import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.tile.IafTileEntityRegistry;
import com.github.alexthe666.iceandfire.item.*;
import com.github.alexthe666.iceandfire.message.IafClientNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Port: the Fabric client entrypoint ("client" in fabric.mod.json). Replaces the Forge mod bus subscriber
 * (FMLClientSetupEvent, RegisterShadersEvent) and ClientProxy#clientInit.
 */
public class IafClientSetup implements ClientModInitializer {

    public static TabulaModel FIRE_DRAGON_BASE_MODEL;
    public static TabulaModel ICE_DRAGON_BASE_MODEL;
    public static TabulaModel SEA_SERPENT_BASE_MODEL;
    public static TabulaModel LIGHTNING_DRAGON_BASE_MODEL;
    public static final Identifier GHOST_CHEST_LOCATION = Identifier.fromNamespaceAndPath(IceAndFire.MODID, "models/ghost/ghost_chest");
    public static final Identifier GHOST_CHEST_LEFT_LOCATION = Identifier.fromNamespaceAndPath(IceAndFire.MODID, "models/ghost/ghost_chest_left");
    public static final Identifier GHOST_CHEST_RIGHT_LOCATION = Identifier.fromNamespaceAndPath(IceAndFire.MODID, "models/ghost/ghost_chest_right");

    @Override
    public void onInitializeClient() {
        IafClientNetwork.registerReceivers();
        IceAndFire.PROXY.clientInit();
    }

    public static void clientInit() {
        // Port: was FMLClientSetupEvent#enqueueWork (setupClient); the models must exist before the renderers are created
        setupClient();
        // Port: RegisterShadersEvent -> the dread portal shader is a 26.3 render pipeline (registered when loaded)
        IafRenderType.init();
        IafKeybindRegistry.init();
        com.github.alexthe666.iceandfire.event.ClientEvents.register();
        com.github.alexthe666.iceandfire.event.PlayerRenderEvents.register();
        ParticleGroupRegistry.register(IafCustomParticle.RENDER_TYPE, IafCustomParticle.Group::new);
        registerItemRenderers();
        registerArmorRenderers();

        EntityRendererRegistry.register(IafEntityRegistry.FIRE_DRAGON.get(), x -> new RenderDragonBase(x, FIRE_DRAGON_BASE_MODEL, 0));
        EntityRendererRegistry.register(IafEntityRegistry.ICE_DRAGON.get(), manager -> new RenderDragonBase(manager, ICE_DRAGON_BASE_MODEL, 1));
        EntityRendererRegistry.register(IafEntityRegistry.LIGHTNING_DRAGON.get(), manager -> new RenderLightningDragon(manager, LIGHTNING_DRAGON_BASE_MODEL, 2));
        EntityRendererRegistry.register(IafEntityRegistry.DRAGON_EGG.get(), RenderDragonEgg::new);
        EntityRendererRegistry.register(IafEntityRegistry.DRAGON_ARROW.get(), RenderDragonArrow::new);
        EntityRendererRegistry.register(IafEntityRegistry.DRAGON_SKULL.get(), manager -> new RenderDragonSkull(manager, FIRE_DRAGON_BASE_MODEL, ICE_DRAGON_BASE_MODEL, LIGHTNING_DRAGON_BASE_MODEL));
        EntityRendererRegistry.register(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), manager -> new RenderDragonFireCharge(manager, true));
        EntityRendererRegistry.register(IafEntityRegistry.ICE_DRAGON_CHARGE.get(), manager -> new RenderDragonFireCharge(manager, false));
        EntityRendererRegistry.register(IafEntityRegistry.LIGHTNING_DRAGON_CHARGE.get(), RenderDragonLightningCharge::new);
        EntityRendererRegistry.register(IafEntityRegistry.HIPPOGRYPH_EGG.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(IafEntityRegistry.HIPPOGRYPH.get(), RenderHippogryph::new);
        EntityRendererRegistry.register(IafEntityRegistry.STONE_STATUE.get(), RenderStoneStatue::new);
        EntityRendererRegistry.register(IafEntityRegistry.GORGON.get(), RenderGorgon::new);
        EntityRendererRegistry.register(IafEntityRegistry.PIXIE.get(), RenderPixie::new);
        EntityRendererRegistry.register(IafEntityRegistry.CYCLOPS.get(), RenderCyclops::new);
        EntityRendererRegistry.register(IafEntityRegistry.SIREN.get(), RenderSiren::new);
        EntityRendererRegistry.register(IafEntityRegistry.HIPPOCAMPUS.get(), RenderHippocampus::new);
        EntityRendererRegistry.register(IafEntityRegistry.DEATH_WORM.get(), RenderDeathWorm::new);
        EntityRendererRegistry.register(IafEntityRegistry.DEATH_WORM_EGG.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(IafEntityRegistry.COCKATRICE.get(), RenderCockatrice::new);
        EntityRendererRegistry.register(IafEntityRegistry.COCKATRICE_EGG.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(IafEntityRegistry.STYMPHALIAN_BIRD.get(), RenderStymphalianBird::new);
        EntityRendererRegistry.register(IafEntityRegistry.STYMPHALIAN_FEATHER.get(), RenderStymphalianFeather::new);
        EntityRendererRegistry.register(IafEntityRegistry.STYMPHALIAN_ARROW.get(), RenderStymphalianArrow::new);
        EntityRendererRegistry.register(IafEntityRegistry.TROLL.get(), RenderTroll::new);
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_WORKER.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexWorker(), 0.5F));
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_SOLDIER.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexSoldier(), 0.75F));
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_QUEEN.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexQueen(), 1.25F));
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_EGG.get(), RenderMyrmexEgg::new);
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_SENTINEL.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexSentinel(), 0.85F));
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_ROYAL.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexRoyal(), 0.75F));
        EntityRendererRegistry.register(IafEntityRegistry.MYRMEX_SWARMER.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexRoyal(), 0.25F));
        EntityRendererRegistry.register(IafEntityRegistry.AMPHITHERE.get(), RenderAmphithere::new);
        EntityRendererRegistry.register(IafEntityRegistry.AMPHITHERE_ARROW.get(), RenderAmphithereArrow::new);
        EntityRendererRegistry.register(IafEntityRegistry.SEA_SERPENT.get(), manager -> new RenderSeaSerpent(manager, SEA_SERPENT_BASE_MODEL));
        EntityRendererRegistry.register(IafEntityRegistry.SEA_SERPENT_BUBBLES.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.SEA_SERPENT_ARROW.get(), RenderSeaSerpentArrow::new);
        EntityRendererRegistry.register(IafEntityRegistry.CHAIN_TIE.get(), RenderChainTie::new);
        EntityRendererRegistry.register(IafEntityRegistry.PIXIE_CHARGE.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.TIDE_TRIDENT.get(), RenderTideTrident::new);
        EntityRendererRegistry.register(IafEntityRegistry.MOB_SKULL.get(), manager -> new RenderMobSkull(manager, SEA_SERPENT_BASE_MODEL));
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_SCUTTLER.get(), RenderDreadScuttler::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_GHOUL.get(), RenderDreadGhoul::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_BEAST.get(), RenderDreadBeast::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_SCUTTLER.get(), RenderDreadScuttler::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_THRALL.get(), RenderDreadThrall::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_LICH.get(), RenderDreadLich::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_LICH_SKULL.get(), RenderDreadLichSkull::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_KNIGHT.get(), RenderDreadKnight::new);
        EntityRendererRegistry.register(IafEntityRegistry.DREAD_HORSE.get(), RenderDreadHorse::new);
        EntityRendererRegistry.register(IafEntityRegistry.HYDRA.get(), RenderHydra::new);
        EntityRendererRegistry.register(IafEntityRegistry.HYDRA_BREATH.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.HYDRA_ARROW.get(), RenderHydraArrow::new);
        EntityRendererRegistry.register(IafEntityRegistry.SLOW_MULTIPART.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.DRAGON_MULTIPART.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.CYCLOPS_MULTIPART.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.HYDRA_MULTIPART.get(), RenderNothing::new);
        EntityRendererRegistry.register(IafEntityRegistry.GHOST.get(), RenderGhost::new);
        EntityRendererRegistry.register(IafEntityRegistry.GHOST_SWORD.get(), RenderGhostSword::new);


        BlockEntityRendererRegistry.register(IafTileEntityRegistry.PODIUM.get(), RenderPodium::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.IAF_LECTERN.get(), RenderLectern::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.EGG_IN_ICE.get(), RenderEggInIce::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.PIXIE_HOUSE.get(), RenderPixieHouse::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.PIXIE_JAR.get(), RenderJar::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.DREAD_PORTAL.get(), RenderDreadPortal::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.DREAD_SPAWNER.get(), RenderDreadSpawner::new);
        BlockEntityRendererRegistry.register(IafTileEntityRegistry.GHOST_CHEST.get(), RenderGhostChest::new);
    }

    public static void setupClient() {
        IafGuiRegistry.register();
        EnumSeaSerpentAnimations.initializeSerpentModels();
        DragonAnimationsLibrary.register(EnumDragonPoses.values(), EnumDragonModelTypes.values());

        try {
            SEA_SERPENT_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/seaserpent/seaserpent_base"), new SeaSerpentTabulaModelAnimator());
            FIRE_DRAGON_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/firedragon/firedragon_ground"), new FireDragonTabulaModelAnimator());
            ICE_DRAGON_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/icedragon/icedragon_ground"), new IceDragonTabulaModelAnimator());
            LIGHTNING_DRAGON_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/lightningdragon/lightningdragon_ground"), new LightningTabulaDragonAnimator());
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Port: ItemBlockRenderTypes.setRenderLayer (cutout: piles, lectern, podiums, lilies, ice spikes, biolights,
        // dread stone face, torches, jars, pixie houses, dread spawner; translucent: myrmex resin, egg in ice) no longer
        // exists in 26.3: the chunk layer of a block quad is chosen from the transparency of its texture.

        // Port: the ItemProperties (pulling/pull, iceorfire, has_dragon, throwing) are item model properties in
        // assets/iceandfire/items/*.json now.
    }

    /**
     * Port: Forge IClientItemExtensions#getCustomRenderer -> 26.3 special item models (types used by
     * assets/iceandfire/items/*.json).
     */
    private static void registerItemRenderers() {
        IafSpecialItemRenderer.register("block_entity_item", IceAndFireTEISR::new);
        IafSpecialItemRenderer.register("gorgon_head", () -> new RenderGorgonHead(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()));
        IafSpecialItemRenderer.register("deathworm_gauntlet", () -> new RenderDeathWormGauntlet(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()));
        IafSpecialItemRenderer.register("troll_weapon", () -> new RenderTrollWeapon(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()));
        IafSpecialItemRenderer.register("tide_trident", () -> new RenderTideTridentItem(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()));
    }

    /**
     * Port: Forge IClientItemExtensions#getHumanoidArmorModel -> Fabric ArmorRenderer (same model choice as the
     * original item classes, inner model for helmet and leggings).
     */
    private static void registerArmorRenderers() {
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (!IceAndFire.MODID.equals(id.getNamespace())) {
                continue;
            }
            Function<Boolean, ? extends ArmorModelBase> model = null;
            BiFunction<ItemStack, EquipmentSlot, String> texture = null;
            if (item instanceof ItemSilverArmor armor) {
                model = ModelSilverArmor::new;
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            } else if (item instanceof ItemCopperArmor armor) {
                model = ModelCopperArmor::new;
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            } else if (item instanceof ItemDeathwormArmor armor) {
                model = inner -> new ModelDeathWormArmor(ModelDeathWormArmor.getBakedModel(inner));
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            } else if (item instanceof ItemTrollArmor armor) {
                model = ModelTrollArmor::new;
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            } else if (item instanceof ItemSeaSerpentArmor armor) {
                model = ModelSeaSerpentArmor::new;
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            } else if (item instanceof ItemScaleArmor armor) {
                DragonType dragonType = armor.armor_type.eggType.dragonType;
                if (DragonType.FIRE == dragonType) {
                    model = ModelFireDragonScaleArmor::new;
                } else if (DragonType.ICE == dragonType) {
                    model = ModelIceDragonScaleArmor::new;
                } else if (DragonType.LIGHTNING == dragonType) {
                    model = ModelLightningDragonScaleArmor::new;
                }
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            } else if (item instanceof ItemDragonsteelArmor armor) {
                String path = id.getPath();
                if (path.startsWith("dragonsteel_fire_")) {
                    model = ModelDragonsteelFireArmor::new;
                } else if (path.startsWith("dragonsteel_ice_")) {
                    model = ModelDragonsteelIceArmor::new;
                } else if (path.startsWith("dragonsteel_lightning_")) {
                    model = ModelDragonsteelLightningArmor::new;
                }
                texture = (stack, slot) -> armor.getArmorTexture(stack, null, slot, null);
            }
            if (model != null) {
                ArmorRenderer.register(new IafArmorRenderer(model, texture), item);
            }
        }
    }
}
