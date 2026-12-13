package com.github.alexthe666.iceandfire.entity.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;

public class TileEntityDreadSpawner extends SpawnerBlockEntity {
    private final BlockEntityType<?> type;
    private final DreadSpawnerBaseLogic spawner = new DreadSpawnerBaseLogic() {
        @Override
        public void broadcastEvent(Level p_155767_, @NotNull BlockPos p_155768_, int p_155769_) {
            p_155767_.blockEvent(p_155768_, Blocks.SPAWNER, p_155769_, 0);
        }

        @Override
        public void setNextSpawnData(@Nullable Level p_155771_, @NotNull BlockPos p_155772_, @NotNull SpawnData p_155773_) {
            super.setNextSpawnData(p_155771_, p_155772_, p_155773_);
            if (p_155771_ != null) {
                BlockState blockstate = p_155771_.getBlockState(p_155772_);
                p_155771_.sendBlockUpdated(p_155772_, blockstate, blockstate, 4);
            }

        }

        // Port: Forge-only BaseSpawner#getSpawnerBlockEntity (used by Forge spawn events), removed:
        // @Override
        // @javax.annotation.Nullable
        // public net.minecraft.world.level.block.entity.BlockEntity getSpawnerBlockEntity() {
        //     return TileEntityDreadSpawner.this;
        // }
    };

    public TileEntityDreadSpawner(BlockPos pos, BlockState state) {
        super(pos, state);
        this.type = IafTileEntityRegistry.DREAD_SPAWNER.get();
    }

    // Port: SpawnerBlockEntity always uses the vanilla MOB_SPAWNER type, which does not accept the dread spawner
    // block. 26.3 validates the state when the block entity is created, so check against our own type instead.
    @Override
    public boolean isValidBlockState(@NotNull BlockState blockState) {
        return IafTileEntityRegistry.DREAD_SPAWNER.get().isValid(blockState);
    }

    @Override
    public @NotNull Holder<BlockEntityType<?>> typeHolder() {
        return this.getType().builtInRegistryHolder();
    }

    @Override
    public void loadAdditional(@NotNull ValueInput p_155760_) {
        super.loadAdditional(p_155760_);
        this.spawner.load(this.level, this.worldPosition, p_155760_);
    }

    public void save(ValueOutput p_59795_) {
        super.saveAdditional(p_59795_);
        this.spawner.save(p_59795_);
    }

    public static void clientTick(Level p_155755_, BlockPos p_155756_, BlockState p_155757_, TileEntityDreadSpawner p_155758_) {
        p_155758_.spawner.clientTick(p_155755_, p_155756_);
    }

    public static void serverTick(Level p_155762_, BlockPos p_155763_, BlockState p_155764_, TileEntityDreadSpawner p_155765_) {
        p_155765_.spawner.serverTick((ServerLevel) p_155762_, p_155763_);
    }

    @Override
    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.save(output);
        CompoundTag compoundtag = output.buildResult();
        compoundtag.remove("SpawnPotentials");
        return compoundtag;
    }

    @Override
    public boolean triggerEvent(int p_59797_, int p_59798_) {
        return this.spawner.onEventTriggered(this.level, p_59797_) || super.triggerEvent(p_59797_, p_59798_);
    }

    // Port: onlyOpCanSetNbt moved to the block entity type (canPotentiallyExecuteCommands in IafTileEntityRegistry)

    @Override
    public @NotNull BaseSpawner getSpawner() {
        return this.spawner;
    }

    @Override
    public @NotNull BlockEntityType<?> getType() {
        return this.type != null ? this.type : super.getType();
    }

}