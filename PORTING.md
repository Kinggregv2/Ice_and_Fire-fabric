# Ice and Fire: Forge 1.20.1 → Fabric 26.3 port

The goal is a **1:1 port**. Gameplay, stats, AI, animations, textures, sounds, worldgen layout and config keys must
behave exactly like the original 1.20.1 Forge version (upstream `AlexModGuy/Ice_and_Fire`, branch `1.20`, the base
commit of this branch). Only translate the code to the new APIs. Do not "improve", rebalance or redesign anything.
Keep every original comment and class/method/field name unless the API forces a change.

Where a vanilla API was removed and there is no direct replacement, re-implement the old behaviour with the closest
equivalent (copy the old vanilla logic if needed) and add a short `// Port:` comment explaining why.

## Toolchain

* Minecraft 26.3 (unobfuscated, official Mojang names), Java 25, Fabric Loader 0.20.1, Fabric API 0.169.0+26.3,
  Loom 1.19 (`net.fabricmc.fabric-loom`). One source set (`src/main`), client code is only reached through
  `ClientProxy` / `IafClientSetup`, never from common code.
* Build: `JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 ./gradlew compileJava`
* The original Forge sources are the first parent commit of this branch (`git show 3bb3d54^:src/main/java/...`).

## Package layout

* `com.github.alexthe666.iceandfire.citadel` – the parts of AlexModGuy's Citadel library the mod uses, bundled and
  ported (Citadel has no Fabric 26.3 version). Same class names, new package.
* `com.github.alexthe666.iceandfire.compat.forge` – small shims that keep the original code shape:
  * `DeferredRegister` / `RegistryObject` – same API as Forge (`register(name, supplier)`, `.get()`, `.getId()`).
    `DeferredRegister.create(Registries.ITEM, MODID)`; `IceAndFire#onInitialize` calls `X.register()`.
  * `RegistrationContext.itemProps()` / `blockProps()` / `blockPropsCopy(block)` – **use instead of
    `new Item.Properties()` / `BlockBehaviour.Properties.of()` / `copy()`**. They attach the registry key that is
    required since 1.21.2 (only valid while `DeferredRegister` constructs the entry).
  * `NetworkEvent` (`Context`, `NetworkDirection`, `LogicalSide`) – original message handlers stay unchanged.
  * `ForgeConfigSpec` – same builder API and same TOML files (`config/iceandfire-common.toml`, `-client.toml`).
  * `Event`, `Cancelable`, `LivingEvent`, `MinecraftForge.EVENT_BUS` – the mod's own API events
    (`GenericGriefEvent`, `DragonFireEvent`, ...) keep working; `post()` returns true when canceled.
  * `ItemNbt` – the old item stack NBT tag now lives in `minecraft:custom_data`. Read with `ItemNbt.getTag(stack)`
    (copy, may be null), write with `ItemNbt.setTag` / `ItemNbt.update(stack, tag -> ...)`. Never mutate a copy and
    expect it to persist.
  * `NbtCompat` – `createUUID` / `loadUUID` / `hasUUID` / `getUUID` / `putUUID` (removed from vanilla).
* Networking: `message/IafNetwork` (payload wrapper for each original message class, both directions).
  `IceAndFire.sendMSGToServer/ToAll/ToPlayer` keep their signatures. `CapabilityHandler.sendToTracking(entity, msg)`
  replaces `PacketDistributor.TRACKING_ENTITY(_AND_SELF)`.
* Forge capability `EntityData` → Fabric data attachment, `EntityDataProvider.getCapability(entity)` now returns
  `Optional<EntityData>` (`ifPresent` works as before).

## Forge → Fabric mapping

| Forge | Fabric 26.3 |
|---|---|
| `@Mod.EventBusSubscriber` + `@SubscribeEvent` | explicit `register()` methods that hook Fabric API events, or a mixin when there is no event. Put mixins in `com.github.alexthe666.iceandfire.mixin` (client ones in `mixin.client`) and list them in `iceandfire.mixins.json`. |
| `ForgeRegistries.X.getKey/getValue` | `BuiltInRegistries.X.getKey / getValue` |
| `@OnlyIn(Dist.CLIENT)` | removed (single source set); client-only code must stay in client classes |
| `DistExecutor` | `IceAndFire.PROXY` |
| `Tags.Items/Blocks/Biomes` (forge:) | `ConventionalItemTags/BlockTags/BiomeTags` (c:) |
| `IForgeItem` / `IForgeBlock` / `IForgeEntity` overrides | find the vanilla or Fabric API hook; otherwise a mixin calling an interface the mod's class implements |
| `ItemStackHandler`, `IItemHandler` | `SimpleContainer` / vanilla `Container` (or Fabric Transfer API where hoppers must interact) |
| `LazyOptional` | `Optional` |
| `ServerLifecycleHooks.getCurrentServer()` | `IceAndFire.getServer()` |

## Vanilla 1.20.1 → 26.3 cheat sheet (verify against the decompiled sources!)

Decompiled 26.3 sources: run `./gradlew genSources` once; the jar is in
`.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-*/26.3/*-sources.jar`. Fabric API sources:
`git clone -b 26.3 https://github.com/FabricMC/fabric`. **Always read the real 26.3 class before porting against it.**

* `ResourceLocation` → `Identifier` (`fromNamespaceAndPath`, `parse`, `withDefaultNamespace`) – already done.
* `level.isClientSide` → `level.isClientSide()` – already done.
* NBT: `CompoundTag.getInt("x")` now returns Optional – use `getIntOr("x", 0)` (already applied to literal keys),
  `getCompoundOrEmpty`, `getListOrEmpty`, `getIntArray(..).orElse(...)`, `contains(key)` (no type arg).
* Entity save: `addAdditionalSaveData(ValueOutput)` / `readAdditionalSaveData(ValueInput)`; inventories via
  `ContainerHelper`/`ValueOutput.list(name, ItemStack.CODEC)`; use `child(...)`/`childOrEmpty(...)` for sub-compounds.
* `defineSynchedData(SynchedEntityData.Builder builder)` with `builder.define(...)`.
* `hurt(DamageSource, float)` → `hurtServer(ServerLevel, DamageSource, float)` (+ `hurtClient` if needed).
  `doHurtTarget(Entity)` → `doHurtTarget(ServerLevel, Entity)`.
* `MobSpawnType` → `EntitySpawnReason`; `finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)`.
* `BlockPathTypes` → `PathType`; `MobType` removed (use entity type tags, e.g. `EntityTypeTags.UNDEAD`).
* Attributes are `Holder<Attribute>`; `Attributes.GENERIC_*` lost the prefix (`Attributes.MAX_HEALTH`).
* `InteractionResultHolder<ItemStack>` → `InteractionResult` (`InteractionResult.SUCCESS`, `.CONSUME`,
  `InteractionResult.SUCCESS.heldItemTransformedTo(stack)`).
* Tools/armor: no `SwordItem`/`ArmorItem`/`Tier`. Use `Item.Properties#sword/pickaxe/axe/shovel/hoe(ToolMaterial, dmg, speed)`
  and `humanoidArmor(ArmorMaterial, ArmorType)`. `ArmorMaterial` uses `EquipmentAsset` keys; armor layer textures
  move to `assets/iceandfire/textures/entity/equipment/humanoid(_leggings)/<name>.png` + `assets/iceandfire/equipment/<name>.json`.
* Item NBT → data components (see `ItemNbt`). Enchantments are data-driven (`Holder<Enchantment>`, look up via
  `level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)`).
* Rendering (client):
  * `EntityRenderer<T, S extends EntityRenderState>`: `extractRenderState(entity, state, partialTick)` then
    `submit(state, poseStack, SubmitNodeCollector, CameraRenderState)`. Rendering is deferred.
  * **Citadel models** (`AdvancedEntityModel`, `TabulaModel`, `AdvancedModelBox`) keep their own geometry and
    animation code. The renderer stores the entity (and partial tick) in its render state, calls the original
    `setupAnim`/animator code at submit time and submits the geometry with
    `submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> ...)`. Because rendering is
    deferred and models are shared between entities, bake the posed vertices at submit time (record them) and only
    replay them in the callback.
  * GUI: `GuiGraphics` → `GuiGraphicsExtractor`.
* Worldgen changed substantially in 26.x (`Feature` is now an interface implemented by records, configured features
  were reworked). Read `net.minecraft.world.level.levelgen.feature` and the data files in the 26.3 jar before porting.
* Resource folders: `recipes`→`recipe`, `loot_tables`→`loot_table`, `advancements`→`advancement`,
  `tags/items`→`tags/item`, `tags/blocks`→`tags/block`, `tags/entity_types`→`tags/entity_type`. Item models also need
  `assets/iceandfire/items/<item>.json` definitions. Check every JSON format against vanilla 26.3 data.

## Workflow rules

* Read the original 1.20.1 code and the real 26.3 API before changing anything. Do not guess method names.
* Port, don't rewrite. Keep logic order, constants, random calls and tick timing identical.
* Never stub out behaviour to make it compile. If something truly cannot be ported yet, leave a `// TODO(port):`
  comment with what is missing, and keep the original code in a comment next to it.
* Art (textures, models, sounds) is never generated or redrawn: only moved or converted to new file formats.
