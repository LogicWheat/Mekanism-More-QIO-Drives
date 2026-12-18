package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.FluidDriveItem;
import dev.qiofluiddrive.storage.FluidDriveTier;
import dev.qiofluiddrive.storage.FluidKey;
import dev.qiofluiddrive.storage.StoredFluid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mekanism.api.Action;
import mekanism.common.content.qio.QIODriveData.QIODriveKey;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Live view of one fluid drive sitting in a QIO Drive Array slot. All mutations
 * write straight back to the drive's item component so the item is always the
 * source of truth (and therefore survives removal and upgrades for free).
 */
final class FluidDriveHandle {
    private final QIODriveKey key;
    private final ItemStack stack;
    private final FluidDriveTier tier;
    private final LinkedHashMap<FluidKey, Long> amounts = new LinkedHashMap<>();
    private long totalAmount;

    private FluidDriveHandle(QIODriveKey key, ItemStack stack, FluidDriveItem item) {
        this.key = key;
        this.stack = stack;
        this.tier = item.getFluidTier();
        FluidDriveContents contents = item.getContents(stack);
        for (StoredFluid stored : contents.resolveFluids()) {
            if (amounts.put(stored.key(), stored.amount()) == null) {
                totalAmount = saturatedAdd(totalAmount, stored.amount());
            }
        }
        // Never trust a stale/hand-edited component to exceed this drive's capacity.
        if (totalAmount > tier.getCapacityMb()) {
            trimToCapacity();
        }
    }

    @Nullable
    static FluidDriveHandle create(QIODriveKey key) {
        ItemStack stack = key.getDriveStack();
        if (stack.getItem() instanceof FluidDriveItem item) {
            return new FluidDriveHandle(key, stack, item);
        }
        return null;
    }

    QIODriveKey key() {
        return key;
    }

    FluidDriveTier tier() {
        return tier;
    }

    int getTypeCount() {
        return amounts.size();
    }

    int getTypeCapacity() {
        return tier.getTypeCapacity();
    }

    long getTotalAmount() {
        return totalAmount;
    }

    long getCapacity() {
        return tier.getCapacityMb();
    }

    long getRemainingCapacity() {
        return Math.max(0L, getCapacity() - totalAmount);
    }

    long getStored(FluidKey key) {
        return amounts.getOrDefault(key, 0L);
    }

    Map<FluidKey, Long> view() {
        return amounts;
    }

    /**
     * Adds fluid, returning how much was accepted. SIMULATE never touches the
     * item stack.
     */
    long add(FluidKey key, long amount, Action action) {
        if (amount <= 0) {
            return 0;
        }
        long stored = getStored(key);
        long free = getRemainingCapacity();
        if (free == 0 || (stored == 0 && amounts.size() >= getTypeCapacity())) {
            return 0;
        }
        long toAdd = Math.min(amount, free);
        if (action.execute()) {
            amounts.put(key, saturatedAdd(stored, toAdd));
            totalAmount = saturatedAdd(totalAmount, toAdd);
            persist();
        }
        return toAdd;
    }

    /** Removes fluid, returning how much was removed. SIMULATE never mutates. */
    long remove(FluidKey key, long amount, Action action) {
        if (amount <= 0) {
            return 0;
        }
        long stored = getStored(key);
        long removed = Math.min(stored, amount);
        if (removed == 0) {
            return 0;
        }
        if (action.execute()) {
            long remaining = stored - removed;
            if (remaining == 0) {
                amounts.remove(key);
            } else {
                amounts.put(key, remaining);
            }
            totalAmount -= removed;
            persist();
        }
        return removed;
    }

    private void trimToCapacity() {
        long over = totalAmount - getCapacity();
        var iterator = amounts.entrySet().iterator();
        while (over > 0 && iterator.hasNext()) {
            var entry = iterator.next();
            long take = Math.min(over, entry.getValue());
            long left = entry.getValue() - take;
            over -= take;
            if (left == 0) {
                iterator.remove();
            } else {
                entry.setValue(left);
            }
        }
        totalAmount = Math.min(totalAmount, getCapacity());
    }

    private void persist() {
        List<StoredFluid> list = new ArrayList<>(amounts.size());
        for (Map.Entry<FluidKey, Long> entry : amounts.entrySet()) {
            if (entry.getValue() > 0) {
                list.add(new StoredFluid(entry.getKey(), entry.getValue()));
            }
        }
        stack.set(ModDataComponents.FLUID_CONTENTS.get(), list.isEmpty() ? FluidDriveContents.EMPTY : new FluidDriveContents(list));
        // Mark the owning array/block entity dirty so the slot's item stack is saved.
        key.holder().onDataUpdate();
    }

    private static long saturatedAdd(long a, long b) {
        long result = a + b;
        return result < 0 ? Long.MAX_VALUE : result;
    }
}
