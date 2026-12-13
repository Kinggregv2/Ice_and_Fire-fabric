package com.github.alexthe666.iceandfire.entity.tile;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ExtractionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

/**
 * Port: was a Forge {@code IItemHandlerModifiable} exposed below the jar. Now a Fabric transfer API storage with the
 * same behaviour: one slot holding one pixie dust while the jar has produced, extraction only, nothing can be
 * inserted. Extracting clears {@code hasProduced} (restored if the transaction is aborted, like a simulated
 * extraction).
 */
public class PixieJarInvWrapper extends SnapshotParticipant<Boolean> implements SingleSlotStorage<ItemVariant>, ExtractionOnlyStorage<ItemVariant> {

    private final TileEntityJar tile;

    public PixieJarInvWrapper(TileEntityJar tile) {
        this.tile = tile;
    }

    public static PixieJarInvWrapper create(TileEntityJar trashCan) {
        return new PixieJarInvWrapper(trashCan);
    }

    /* Original Forge IItemHandlerModifiable implementation:
    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        // this.tile.hasProduced = false;
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.tile.hasProduced ? new ItemStack(IafItemRegistry.PIXIE_DUST.get()) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (this.tile.hasProduced) {
            if (!simulate)
                this.tile.hasProduced = false;
            return new ItemStack(IafItemRegistry.PIXIE_DUST.get());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
    */

    private ItemStack getStackInSlot() {
        return this.tile.hasProduced ? new ItemStack(IafItemRegistry.PIXIE_DUST.get()) : ItemStack.EMPTY;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        if (this.tile.hasProduced && maxAmount > 0 && resource.matches(getStackInSlot())) {
            updateSnapshots(transaction);
            this.tile.hasProduced = false;
            return 1;
        }
        return 0;
    }

    @Override
    public boolean isResourceBlank() {
        return !this.tile.hasProduced;
    }

    @Override
    public ItemVariant getResource() {
        return ItemVariant.of(getStackInSlot());
    }

    @Override
    public long getAmount() {
        return this.tile.hasProduced ? 1 : 0;
    }

    @Override
    public long getCapacity() {
        return 1;
    }

    @Override
    protected Boolean createSnapshot() {
        return this.tile.hasProduced;
    }

    @Override
    protected void readSnapshot(Boolean snapshot) {
        this.tile.hasProduced = snapshot;
    }
}
