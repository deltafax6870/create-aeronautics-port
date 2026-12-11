package dev.simulated_team.simulated.multiloader.inventory.neoforge;

import com.google.common.collect.MapMaker;
import dev.simulated_team.simulated.multiloader.inventory.AbstractContainer;
import dev.simulated_team.simulated.multiloader.inventory.ItemInfoWrapper;
import dev.simulated_team.simulated.multiloader.inventory.ContainerSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import java.util.Map;

/** Native transaction view; container notifications are emitted only on root commit. */
public final class NativeContainerHandler extends SnapshotJournal<ItemStack[]> implements ResourceHandler<ItemResource> {
    private static final Map<AbstractContainer, NativeContainerHandler> CACHE = new MapMaker().weakKeys().weakValues().makeMap();
    private final AbstractContainer container;
    private ItemStack[] pending;
    private NativeContainerHandler(AbstractContainer container) { this.container = container; }
    public static NativeContainerHandler of(AbstractContainer container) { return CACHE.computeIfAbsent(container, NativeContainerHandler::new); }
    private boolean valid(int index) { return index >= 0 && index < size(); }
    private ItemStack stack(int index) {
        if (!valid(index)) return ItemStack.EMPTY;
        var slot = container.getStorageSlot(index);
        if (slot != ContainerSlot.EMPTY && slot.getParent() != container) return of(slot.getParent()).stack(slot.getIndex());
        return pending == null ? container.getItem(index) : pending[index];
    }
    @Override public int size() { return container.getContainerSize(); }
    @Override public ItemResource getResource(int index) { return ItemResource.of(stack(index)); }
    @Override public long getAmountAsLong(int index) { return stack(index).getCount(); }
    @Override public long getCapacityAsLong(int index, ItemResource resource) {
        if (!valid(index) || !resource.isEmpty() && !isValid(index, resource)) return 0;
        var slot = container.getStorageSlot(index);
        if (slot != ContainerSlot.EMPTY && slot.getParent() != container) return of(slot.getParent()).getCapacityAsLong(slot.getIndex(), resource);
        if (!resource.isEmpty() && !isValid(index, resource)) return 0;
        return Math.min(container.getMaxStackSize(), resource.isEmpty() ? 64 : resource.toStack(1).getMaxStackSize());
    }
    @Override public boolean isValid(int index, ItemResource resource) {
        if (!valid(index) || resource.isEmpty()) return false;
        var slot = container.getInsertionSlot(index);
        if (slot == ContainerSlot.EMPTY) return false;
        if (slot.getParent() != container) return of(slot.getParent()).isValid(slot.getIndex(), resource);
        return container.canInsertItem(ItemInfoWrapper.generateFromStack(resource.toStack(1)), slot);
    }

    private void prepare(TransactionContext transaction) {
        updateSnapshots(transaction);
        if (pending == null) {
            pending = new ItemStack[size()];
            for (int i = 0; i < pending.length; i++) pending[i] = container.getItem(i).copy();
        }
    }
    @Override public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (resource.isEmpty()) throw new IllegalArgumentException("Cannot insert an empty item resource");
        if (!isValid(index, resource) || amount == 0) return 0;
        var target = container.getInsertionSlot(index);
        if (target.getParent() != container) return of(target.getParent()).insert(target.getIndex(), resource, amount, transaction);
        ItemStack old = stack(index);
        if (!old.isEmpty() && !resource.matches(old)) return 0;
        int inserted = (int)Math.min(amount, Math.max(0, getCapacityAsLong(index, resource) - old.getCount()));
        if (inserted == 0) return 0;
        int count = old.getCount() + inserted;
        prepare(transaction);
        pending[index] = resource.toStack(count);
        return inserted;
    }
    @Override public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (resource.isEmpty()) throw new IllegalArgumentException("Cannot extract an empty item resource");
        if (!valid(index) || amount == 0) return 0;
        var target = container.getExtractionSlot(index);
        if (target == ContainerSlot.EMPTY) return 0;
        if (target.getParent() != container) return of(target.getParent()).extract(target.getIndex(), resource, amount, transaction);
        if (!container.canExtractFromSlot(target)) return 0;
        ItemStack old = stack(index);
        if (!resource.matches(old)) return 0;
        int extracted = Math.min(amount, old.getCount());
        if (extracted == 0) return 0;
        int count = old.getCount() - extracted;
        prepare(transaction);
        pending[index] = resource.toStack(count);
        return extracted;
    }
    @Override protected ItemStack[] createSnapshot() {
        if (pending == null) return null;
        ItemStack[] snapshot = new ItemStack[pending.length];
        for (int i = 0; i < pending.length; i++) snapshot[i] = pending[i].copy();
        return snapshot;
    }
    @Override protected void revertToSnapshot(ItemStack[] snapshot) { pending = snapshot; }
    @Override protected void onRootCommit(ItemStack[] original) {
        ItemStack[] committed = pending;
        pending = null;
        if (committed != null) for (int i = 0; i < committed.length; i++) {
            if (!ItemStack.matches(container.getItem(i), committed[i])) container.setItem(i, committed[i]);
        }
    }
}
