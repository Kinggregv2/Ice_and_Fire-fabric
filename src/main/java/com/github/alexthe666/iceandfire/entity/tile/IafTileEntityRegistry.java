package com.github.alexthe666.iceandfire.entity.tile;

import net.minecraft.core.registries.Registries;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.github.alexthe666.iceandfire.compat.forge.DeferredRegister;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import com.github.alexthe666.iceandfire.compat.forge.RegistryObject;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class IafTileEntityRegistry {

    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, IceAndFire.MODID);

    //@formatter:off
    public static final RegistryObject<BlockEntityType<TileEntityLectern>> IAF_LECTERN = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityLectern::new, IafBlockRegistry.LECTERN.get()), "lectern");
    public static final RegistryObject<BlockEntityType<TileEntityPodium>> PODIUM = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityPodium::new, IafBlockRegistry.PODIUM_OAK.get(), IafBlockRegistry.PODIUM_BIRCH.get(), IafBlockRegistry.PODIUM_SPRUCE.get(), IafBlockRegistry.PODIUM_JUNGLE.get(), IafBlockRegistry.PODIUM_DARK_OAK.get(), IafBlockRegistry.PODIUM_ACACIA.get(), IafBlockRegistry.PODIUM_CRIMSON.get(), IafBlockRegistry.PODIUM_WARPED.get(), IafBlockRegistry.PODIUM_MANGROVE.get(), IafBlockRegistry.PODIUM_CHERRY.get()), "podium");
    public static final RegistryObject<BlockEntityType<TileEntityEggInIce>> EGG_IN_ICE = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityEggInIce::new, IafBlockRegistry.EGG_IN_ICE.get()), "egginice");
    public static final RegistryObject<BlockEntityType<TileEntityPixieHouse>> PIXIE_HOUSE = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityPixieHouse::new, IafBlockRegistry.PIXIE_HOUSE_MUSHROOM_RED.get(), IafBlockRegistry.PIXIE_HOUSE_MUSHROOM_BROWN.get(), IafBlockRegistry.PIXIE_HOUSE_OAK.get(), IafBlockRegistry.PIXIE_HOUSE_BIRCH.get(), IafBlockRegistry.PIXIE_HOUSE_BIRCH.get(), IafBlockRegistry.PIXIE_HOUSE_SPRUCE.get(), IafBlockRegistry.PIXIE_HOUSE_DARK_OAK.get()), "pixie_house");
    public static final RegistryObject<BlockEntityType<TileEntityJar>> PIXIE_JAR = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityJar::new, IafBlockRegistry.JAR_EMPTY.get(), IafBlockRegistry.JAR_PIXIE_0.get(), IafBlockRegistry.JAR_PIXIE_1.get(), IafBlockRegistry.JAR_PIXIE_2.get(), IafBlockRegistry.JAR_PIXIE_3.get(), IafBlockRegistry.JAR_PIXIE_4.get()), "pixie_jar",
        // Port: Forge item handler capability (pixie dust can be pulled out from below)
        type -> ItemStorage.SIDED.registerForBlockEntity(TileEntityJar::getItemStorage, type));
    public static final RegistryObject<BlockEntityType<TileEntityMyrmexCocoon>> MYRMEX_COCOON = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityMyrmexCocoon::new, IafBlockRegistry.DESERT_MYRMEX_COCOON.get(), IafBlockRegistry.JUNGLE_MYRMEX_COCOON.get()), "myrmex_cocoon");
    public static final RegistryObject<BlockEntityType<TileEntityDragonforge>> DRAGONFORGE_CORE = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityDragonforge::new, IafBlockRegistry.DRAGONFORGE_FIRE_CORE.get(), IafBlockRegistry.DRAGONFORGE_ICE_CORE.get(), IafBlockRegistry.DRAGONFORGE_FIRE_CORE_DISABLED.get(), IafBlockRegistry.DRAGONFORGE_ICE_CORE_DISABLED.get(), IafBlockRegistry.DRAGONFORGE_LIGHTNING_CORE.get(), IafBlockRegistry.DRAGONFORGE_LIGHTNING_CORE_DISABLED.get()), "dragonforge_core");
    public static final RegistryObject<BlockEntityType<TileEntityDragonforgeBrick>> DRAGONFORGE_BRICK = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityDragonforgeBrick::new, IafBlockRegistry.DRAGONFORGE_FIRE_BRICK.get(), IafBlockRegistry.DRAGONFORGE_ICE_BRICK.get(), IafBlockRegistry.DRAGONFORGE_LIGHTNING_BRICK.get()), "dragonforge_brick",
        // Port: Forge item handler capability (forwarded to the connected core)
        type -> ItemStorage.SIDED.registerForBlockEntity(TileEntityDragonforgeBrick::getItemStorage, type));
    public static final RegistryObject<BlockEntityType<TileEntityDragonforgeInput>> DRAGONFORGE_INPUT = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityDragonforgeInput::new, IafBlockRegistry.DRAGONFORGE_FIRE_INPUT.get(), IafBlockRegistry.DRAGONFORGE_ICE_INPUT.get(), IafBlockRegistry.DRAGONFORGE_LIGHTNING_INPUT.get()), "dragonforge_input",
        // Port: Forge item handler capability (forwarded to the connected core)
        type -> ItemStorage.SIDED.registerForBlockEntity(TileEntityDragonforgeInput::getItemStorage, type));
    public static final RegistryObject<BlockEntityType<TileEntityDreadPortal>> DREAD_PORTAL = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityDreadPortal::new, IafBlockRegistry.DREAD_PORTAL.get()), "dread_portal");
    public static final RegistryObject<BlockEntityType<TileEntityDreadSpawner>> DREAD_SPAWNER = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityDreadSpawner::new, IafBlockRegistry.DREAD_SPAWNER.get())
        .canPotentiallyExecuteCommands(true) /* Port: was TileEntityDreadSpawner#onlyOpCanSetNbt */, "dread_spawner");
    public static final RegistryObject<BlockEntityType<TileEntityGhostChest>> GHOST_CHEST = registerTileEntity(() -> FabricBlockEntityTypeBuilder.create(TileEntityGhostChest::new, IafBlockRegistry.GHOST_CHEST.get()), "ghost_chest");


    public static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> registerTileEntity(
            Supplier<FabricBlockEntityTypeBuilder<T>> supplier, String entityName) {
        // Port: BlockEntityType.Builder was removed; Fabric's builder takes the same factory and blocks
        return TYPES.register(entityName, () -> supplier.get().build());
    }

    // Port: registers the Fabric transfer API lookups that replace the Forge capabilities once the type exists
    public static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> registerTileEntity(
            Supplier<FabricBlockEntityTypeBuilder<T>> supplier, String entityName, Consumer<BlockEntityType<T>> afterBuild) {
        return TYPES.register(entityName, () -> {
            BlockEntityType<T> type = supplier.get().build();
            afterBuild.accept(type);
            return type;
        });
    }
}
