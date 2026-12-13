package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.world.gen.TypedFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class IafWorldData extends SavedData {
    public enum FeatureType {
        SURFACE,
        UNDERGROUND,
        OCEAN
    }

    private static final String IDENTIFIER = IceAndFire.MODID + "_general";
    // Port: SavedData is now (de)serialized through a SavedDataType codec; the CompoundTag load/save methods are kept
    // (file: data/iceandfire/<identifier>.dat, identifiers must be lower case now)
    private static final SavedDataType<IafWorldData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(IceAndFire.MODID, IDENTIFIER.toLowerCase(Locale.ROOT)), IafWorldData::new,
            CompoundTag.CODEC.xmap(IafWorldData::new, data -> data.save(new CompoundTag())), null);
    private static final EnumMap<FeatureType, ArrayList<Map.Entry<String, BlockPos>>> LAST_GENERATED = new EnumMap<>(FeatureType.class);
    static {
        LAST_GENERATED.put(FeatureType.SURFACE, new ArrayList<>());
        LAST_GENERATED.put(FeatureType.UNDERGROUND, new ArrayList<>());
        LAST_GENERATED.put(FeatureType.OCEAN, new ArrayList<>());
    }

    public IafWorldData() { /* Nothing to do */ }

    public IafWorldData(final CompoundTag tag) {
        this.load(tag);
    }

    public static IafWorldData get(final Level world) {
        if (world instanceof ServerLevel) {
            ServerLevel overworld = world.getServer().getLevel(world.dimension());
            SavedDataStorage storage = overworld.getDataStorage();
            IafWorldData data = storage.computeIfAbsent(TYPE);
            data.setDirty();

            return data;
        }

        return null;
    }

    public boolean check(final TypedFeature feature, final BlockPos position, final String id) {
        return check(feature.getFeatureType(), position, id);
    }

    public boolean check(final FeatureType type, final BlockPos position, final String id) {
        ArrayList<Map.Entry<String, BlockPos>> entries = LAST_GENERATED.get(type);

        boolean canGenerate = true;
        List<Map.Entry<String, BlockPos>> toRemove = null;

        for (Map.Entry<String, BlockPos> entry : entries) {
            if (entry.getKey().equals(id)) {
                if (toRemove == null) toRemove = new ArrayList<>();
                toRemove.add(entry);
            }

            canGenerate = position.distSqr(entry.getValue()) > IafConfig.dangerousWorldGenSeparationLimit * IafConfig.dangerousWorldGenSeparationLimit;
        }

        if (toRemove != null) {
            entries.removeAll(toRemove);
        }

        if (entries.size() > 5_000) {
            IceAndFire.LOGGER.debug("Too many BlockPos entries for feature type {} tracked, removing oldest ones", type);
            entries.subList(0, 1_000).clear();
            entries.trimToSize();
        }

        entries.add(Map.entry(id, position));

        return canGenerate;
    }

    /**
     * Read-only view for the locate command: {@link #check} only compares against the last tracked entry, so this is the
     * position the next generated feature of the given type is compared to (null if nothing is tracked).
     */
    public static BlockPos peekLastGenerated(final FeatureType type) {
        ArrayList<Map.Entry<String, BlockPos>> entries = LAST_GENERATED.get(type);

        try {
            return entries.isEmpty() ? null : entries.get(entries.size() - 1).getValue();
        } catch (RuntimeException e) {
            // Worldgen threads may modify the (unsynchronized) list concurrently
            return null;
        }
    }

    public IafWorldData load(final CompoundTag tag) {
        FeatureType[] types = FeatureType.values();

        for (FeatureType type : types) {
            ListTag list = tag.getListOrEmpty(type.toString());

            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompoundOrEmpty(i);
                String id = entry.getStringOr("id", "");
                BlockPos position = readBlockPos(entry.getCompoundOrEmpty("position"));
                LAST_GENERATED.get(type).add(Map.entry(id, position));
            }
        }

        return this;
    }

    public @NotNull CompoundTag save(@NotNull final CompoundTag tag) {
        for (var e : LAST_GENERATED.entrySet()) {
            ListTag listTag = new ListTag();

            for (Map.Entry<String, BlockPos> entry : e.getValue()) {
                CompoundTag subTag = new CompoundTag();
                subTag.putString("id", entry.getKey());
                subTag.put("position", writeBlockPos(entry.getValue()));

                listTag.add(subTag);
            }

            tag.put(e.getKey().toString(), listTag);
        }

        return tag;
    }

    /** Port: copy of the 1.20.1 NbtUtils#readBlockPos(CompoundTag) (same save format) */
    private static BlockPos readBlockPos(final CompoundTag tag) {
        return new BlockPos(tag.getIntOr("X", 0), tag.getIntOr("Y", 0), tag.getIntOr("Z", 0));
    }

    /** Port: copy of the 1.20.1 NbtUtils#writeBlockPos(BlockPos) */
    private static CompoundTag writeBlockPos(final BlockPos position) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("X", position.getX());
        tag.putInt("Y", position.getY());
        tag.putInt("Z", position.getZ());
        return tag;
    }
}
