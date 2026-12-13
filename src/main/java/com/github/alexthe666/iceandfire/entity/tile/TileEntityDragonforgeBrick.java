package com.github.alexthe666.iceandfire.entity.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;

public class TileEntityDragonforgeBrick extends BlockEntity {

    public TileEntityDragonforgeBrick(BlockPos pos, BlockState state) {
        super(IafTileEntityRegistry.DRAGONFORGE_BRICK.get(), pos, state);
    }

    // Port: was the Forge item handler capability (forwarded to the core); registered with the Fabric transfer
    // API in IafTileEntityRegistry.
    public @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction facing) {
        if (getConnectedTileEntity() != null) {
            return getConnectedTileEntity().getItemStorage(facing);
        }
        return null;
    }

    private TileEntityDragonforge getConnectedTileEntity() {
        for (Direction facing : Direction.values()) {
            if (level.getBlockEntity(worldPosition.relative(facing)) instanceof TileEntityDragonforge) {
                return (TileEntityDragonforge) level.getBlockEntity(worldPosition.relative(facing));
            }
        }
        return null;
    }

}
