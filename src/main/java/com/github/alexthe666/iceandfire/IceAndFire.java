package com.github.alexthe666.iceandfire;

import com.github.alexthe666.iceandfire.command.IafLocateCommand;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.citadel.server.message.AnimationMessage;
import com.github.alexthe666.iceandfire.config.ConfigHolder;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.IafVillagerRegistry;
import com.github.alexthe666.iceandfire.entity.props.CapabilityHandler;
import com.github.alexthe666.iceandfire.entity.props.SyncEntityData;
import com.github.alexthe666.iceandfire.entity.tile.IafTileEntityRegistry;
import com.github.alexthe666.iceandfire.inventory.IafContainerRegistry;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.item.IafTabRegistry;
import com.github.alexthe666.iceandfire.loot.IafLootRegistry;
import com.github.alexthe666.iceandfire.message.*;
import com.github.alexthe666.iceandfire.misc.IafSoundRegistry;
import com.github.alexthe666.iceandfire.recipe.IafBannerPatterns;
import com.github.alexthe666.iceandfire.recipe.IafRecipeRegistry;
import com.github.alexthe666.iceandfire.recipe.IafRecipeSerializers;
import com.github.alexthe666.iceandfire.world.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

public class IceAndFire implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "iceandfire";
    public static boolean DEBUG = true;
    public static String VERSION = "UNKNOWN";
    public static CommonProxy PROXY = createProxy();
    private static @Nullable MinecraftServer server;

    private static CommonProxy createProxy() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                return (CommonProxy) Class.forName("com.github.alexthe666.iceandfire.client.ClientProxy").getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not create client proxy", e);
            }
        }
        return new CommonProxy();
    }

    @Override
    public void onInitialize() {
        FabricLoader.getInstance().getModContainer(MODID).ifPresent(mod -> VERSION = mod.getMetadata().getVersion().getFriendlyString());

        ConfigHolder.load();
        PROXY.init();

        IafSoundRegistry.register();
        IafBlockRegistry.BLOCKS.register();
        IafItemRegistry.ITEMS.register();
        IafTabRegistry.TAB_REGISTER.register();
        IafEntityRegistry.ENTITIES.register();
        IafTileEntityRegistry.TYPES.register();
        IafPlacementFilterRegistry.PLACEMENT_MODIFIER_TYPES.register();
        IafWorldRegistry.FEATURES.register();
        IafRecipeRegistry.RECIPE_TYPE.register();
        IafBannerPatterns.BANNERS.register();
        IafStructureTypes.STRUCTURE_TYPES.register();
        IafContainerRegistry.CONTAINERS.register();
        IafRecipeSerializers.SERIALIZERS.register();
        IafProcessors.PROCESSORS.register();
        IafVillagerRegistry.POI_TYPES.register();
        IafVillagerRegistry.PROFESSIONS.register();

        IafEntityRegistry.init();
        IafRecipeRegistry.init();
        IafWorldRegistry.init();

        registerMessages();
        // Port: the capability (EntityData) listeners were registered by @Mod.EventBusSubscriber
        CapabilityHandler.register();
        IafLocateCommand.register();

        ServerLifecycleEvents.SERVER_STARTING.register(s -> server = s);
        ServerLifecycleEvents.SERVER_STARTED.register(IceAndFire::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> server = null);

        PROXY.setup();
        IafLootRegistry.init();
    }

    private static void onServerStarted(MinecraftServer s) {
        LOGGER.info(IafWorldRegistry.LOADED_FEATURES);
        LOGGER.info(IafEntityRegistry.LOADED_ENTITIES);
        IafWorldRegistry.LOADED_FEATURES.clear();
    }

    public static @Nullable MinecraftServer getServer() {
        return server;
    }

    public static <MSG> void sendMSGToServer(MSG message) {
        PROXY.sendToServer(message);
    }

    public static <MSG> void sendMSGToAll(MSG message) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            IafNetwork.sendToPlayer(message, player);
        }
    }

    public static <MSG> void sendMSGToPlayer(MSG message, ServerPlayer player) {
        IafNetwork.sendToPlayer(message, player);
    }

    private static void registerMessages() {
        IafNetwork.registerMessage(MessageDaytime.class, MessageDaytime::write, MessageDaytime::read, MessageHandler.handle(MessageDaytime.Handler::handle));
        IafNetwork.registerMessage(MessageDeathWormHitbox.class, MessageDeathWormHitbox::write, MessageDeathWormHitbox::read, MessageHandler.handle(MessageDeathWormHitbox.Handler::handle));
        IafNetwork.registerMessage(MessageDragonControl.class, MessageDragonControl::write, MessageDragonControl::read, MessageHandler.handle(MessageDragonControl.Handler::handle));
        IafNetwork.registerMessage(MessageDragonSetBurnBlock.class, MessageDragonSetBurnBlock::write, MessageDragonSetBurnBlock::read, MessageHandler.handle(MessageDragonSetBurnBlock.Handler::handle));
        IafNetwork.registerMessage(MessageDragonSyncFire.class, MessageDragonSyncFire::write, MessageDragonSyncFire::read, MessageHandler.handle(MessageDragonSyncFire.Handler::handle));
        IafNetwork.registerMessage(MessageGetMyrmexHive.class, MessageGetMyrmexHive::write, MessageGetMyrmexHive::read, MessageHandler.handle(MessageGetMyrmexHive.Handler::handle));
        IafNetwork.registerMessage(MessageMyrmexSettings.class, MessageMyrmexSettings::write, MessageMyrmexSettings::read, MessageHandler.handle(MessageMyrmexSettings.Handler::handle));
        IafNetwork.registerMessage(MessageHippogryphArmor.class, MessageHippogryphArmor::write, MessageHippogryphArmor::read, MessageHandler.handle(MessageHippogryphArmor.Handler::handle));
        IafNetwork.registerMessage(MessageMultipartInteract.class, MessageMultipartInteract::write, MessageMultipartInteract::read, MessageHandler.handle(MessageMultipartInteract.Handler::handle));
        IafNetwork.registerMessage(MessagePlayerHitMultipart.class, MessagePlayerHitMultipart::write, MessagePlayerHitMultipart::read, MessageHandler.handle(MessagePlayerHitMultipart.Handler::handle));
        IafNetwork.registerMessage(MessageSetMyrmexHiveNull.class, MessageSetMyrmexHiveNull::write, MessageSetMyrmexHiveNull::read, MessageHandler.handle(MessageSetMyrmexHiveNull.Handler::handle));
        IafNetwork.registerMessage(MessageSirenSong.class, MessageSirenSong::write, MessageSirenSong::read, MessageHandler.handle(MessageSirenSong.Handler::handle));
        IafNetwork.registerMessage(MessageSpawnParticleAt.class, MessageSpawnParticleAt::write, MessageSpawnParticleAt::read, MessageHandler.handle(MessageSpawnParticleAt.Handler::handle));
        IafNetwork.registerMessage(MessageStartRidingMob.class, MessageStartRidingMob::write, MessageStartRidingMob::read, MessageHandler.handle(MessageStartRidingMob.Handler::handle));
        IafNetwork.registerMessage(MessageUpdatePixieHouse.class, MessageUpdatePixieHouse::write, MessageUpdatePixieHouse::read, MessageHandler.handle(MessageUpdatePixieHouse.Handler::handle));
        IafNetwork.registerMessage(MessageUpdatePixieHouseModel.class, MessageUpdatePixieHouseModel::write, MessageUpdatePixieHouseModel::read, MessageHandler.handle(MessageUpdatePixieHouseModel.Handler::handle));
        IafNetwork.registerMessage(MessageUpdatePixieJar.class, MessageUpdatePixieJar::write, MessageUpdatePixieJar::read, MessageHandler.handle(MessageUpdatePixieJar.Handler::handle));
        IafNetwork.registerMessage(MessageUpdatePodium.class, MessageUpdatePodium::write, MessageUpdatePodium::read, MessageHandler.handle(MessageUpdatePodium.Handler::handle));
        IafNetwork.registerMessage(MessageUpdateDragonforge.class, MessageUpdateDragonforge::write, MessageUpdateDragonforge::read, MessageHandler.handle(MessageUpdateDragonforge.Handler::handle));
        IafNetwork.registerMessage(MessageUpdateLectern.class, MessageUpdateLectern::write, MessageUpdateLectern::read, MessageHandler.handle(MessageUpdateLectern.Handler::handle));
        IafNetwork.registerMessage(MessageSyncPath.class, MessageSyncPath::write, MessageSyncPath::read, MessageHandler.handle(MessageSyncPath::handle));
        IafNetwork.registerMessage(MessageSyncPathReached.class, MessageSyncPathReached::write, MessageSyncPathReached::read, MessageHandler.handle(MessageSyncPathReached::handle));
        IafNetwork.registerMessage(MessageSwingArm.class, MessageSwingArm::write, MessageSwingArm::read, MessageHandler.handle(MessageSwingArm.Handler::handle));
        IafNetwork.registerMessage(AnimationMessage.class, AnimationMessage::write, AnimationMessage::read, MessageHandler.handle(AnimationMessage.Handler::handle));
        IafNetwork.registerMessage(SyncEntityData.class, SyncEntityData::encode, SyncEntityData::decode, SyncEntityData::handle);
    }
}
