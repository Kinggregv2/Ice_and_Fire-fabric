package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/**
 * Stores {@link EntityData} on every living entity. The Forge capability became a Fabric data attachment; it is saved
 * under the same NBT layout and synced with the original {@link SyncEntityData} packet.
 */
public class EntityDataProvider {
    public static final Codec<EntityData> CODEC = CompoundTag.CODEC.xmap(tag -> {
        EntityData data = new EntityData();
        data.deserialize(tag);
        return data;
    }, EntityData::serialize);

    public static final AttachmentType<EntityData> ENTITY_DATA = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(IceAndFire.MODID, "entity_data"),
            builder -> builder.persistent(CODEC).initializer(EntityData::new));

    public static Optional<EntityData> getCapability(final Entity entity) {
        if (entity instanceof LivingEntity) {
            return Optional.of(entity.getAttachedOrCreate(ENTITY_DATA));
        }
        return Optional.empty();
    }

    public static void init() {
        // class load registers the attachment type
    }
}
