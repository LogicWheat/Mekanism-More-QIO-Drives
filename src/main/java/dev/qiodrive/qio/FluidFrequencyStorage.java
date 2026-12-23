package dev.qiodrive.qio;

import dev.qiodrive.storage.FluidKey;
import dev.qiodrive.storage.StoredFluid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mekanism.api.Action;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.content.qio.QIODriveData.QIODriveKey;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * Fluid inventory aggregated across the fluid drives attached to one Mekanism
 * QIO frequency. Item and fluid storage are deliberately independent: an array
 * may contain only fluid drives, only item drives, or a mix.
 */
public final class FluidFrequencyStorage {

    private final QIOFrequency frequency;
    private final LinkedHashMap<QIODriveKey, FluidDriveHandle> drives = new LinkedHashMap<>();
    private final LinkedHashMap<FluidKey, Long> totals = new LinkedHashMap<>();
    private long totalAmount;
    private long totalCapacity;
    private long totalTypeCapacity;
    private long revision;

    public FluidFrequencyStorage(QIOFrequency frequency) {
        this.frequency = frequency;
    }

    // ------------------------------------------------------------------
    // Drive lifecycle (called by QIOFrequencyMixin)
    // ------------------------------------------------------------------

    public void onDriveAdded(QIODriveKey key) {
        removeHandle(key);
        FluidDriveHandle handle = FluidDriveHandle.create(key);
        if (handle == null) {
            return;
        }
        drives.put(key, handle);
        recomputeCapacities();
        for (Map.Entry<FluidKey, Long> entry : handle.view().entrySet()) {
            totals.merge(entry.getKey(), entry.getValue(), Long::sum);
            totalAmount += entry.getValue();
        }
        revision++;
    }

    public void onDriveRemoved(QIODriveKey key) {
        if (removeHandle(key)) {
            revision++;
        }
    }

    private boolean removeHandle(QIODriveKey key) {
        FluidDriveHandle handle = drives.remove(key);
        if (handle == null) {
            return false;
        }
        recomputeCapacities();
        for (Map.Entry<FluidKey, Long> entry : handle.view().entrySet()) {
            Long remaining = totals.get(entry.getKey());
            if (remaining == null) {
                continue;
            }
            long left = remaining - entry.getValue();
            totalAmount -= entry.getValue();
            if (left <= 0) {
                totals.remove(entry.getKey());
            } else {
                totals.put(entry.getKey(), left);
            }
        }
        totalAmount = Math.max(0L, totalAmount);
        return true;
    }

    private void recomputeCapacities() {
        long capacity = 0;
        long typeCapacity = 0;
        for (FluidDriveHandle handle : drives.values()) {
            capacity = saturatedAdd(capacity, handle.getCapacity());
            typeCapacity = saturatedAdd(typeCapacity, handle.getTypeCapacity());
        }
        totalCapacity = capacity;
        totalTypeCapacity = typeCapacity;
    }

    private static long saturatedAdd(long a, long b) {
        long result = a + b;
        return result < 0 ? Long.MAX_VALUE : result;
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    public QIOFrequency getFrequency() {
        return frequency;
    }

    public boolean hasDrives() {
        return !drives.isEmpty();
    }

    public int getDriveCount() {
        return drives.size();
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public long getTotalCapacity() {
        return totalCapacity;
    }

    public long getTypeCapacity() {
        return totalTypeCapacity;
    }

    public int getTypeCount() {
        return totals.size();
    }

    public long getRevision() {
        return revision;
    }

    public long getStored(FluidStack stack) {
        return stack.isEmpty() ? 0 : totals.getOrDefault(FluidKey.of(stack), 0L);
    }

    /** Immutable snapshot of stored fluids in insertion order, suitable for syncing. */
    public List<StoredFluid> snapshot() {
        List<StoredFluid> list = new ArrayList<>(totals.size());
        for (Map.Entry<FluidKey, Long> entry : totals.entrySet()) {
            if (entry.getValue() > 0) {
                list.add(new StoredFluid(entry.getKey(), entry.getValue()));
            }
        }
        return Collections.unmodifiableList(list);
    }

    // ------------------------------------------------------------------
    // Mutations
    // ------------------------------------------------------------------

    /**
     * Inserts up to {@code amount} mB of a fluid. The fluid stack's amount is
     * ignored; pass the desired long amount explicitly.
     */
    public long insert(FluidStack resource, long amount, Action action) {
        if (resource.isEmpty() || amount <= 0 || drives.isEmpty() || totalAmount >= totalCapacity) {
            return 0;
        }
        FluidKey key = FluidKey.of(resource);
        if (!totals.containsKey(key) && totals.size() >= totalTypeCapacity) {
            return 0;
        }
        long remaining = Math.min(amount, totalCapacity - totalAmount);
        if (remaining <= 0) {
            return 0;
        }
        long inserted = 0;
        boolean execute = action.execute();
        for (FluidDriveHandle handle : drives.values()) {
            if (remaining <= 0) {
                break;
            }
            long added = handle.add(key, remaining, action);
            if (added > 0) {
                remaining -= added;
                inserted += added;
                if (execute) {
                    totalAmount += added;
                    totals.merge(key, added, Long::sum);
                }
            }
        }
        if (execute && inserted > 0) {
            revision++;
        }
        return inserted;
    }

    public long insert(FluidStack resource, Action action) {
        return insert(resource, resource.getAmount(), action);
    }

    /**
     * Extracts up to {@code amount} mB of the given fluid. The stack's amount
     * is ignored.
     */
    public long extract(FluidStack resource, long amount, Action action) {
        if (resource.isEmpty() || amount <= 0 || totals.isEmpty()) {
            return 0;
        }
        return extractExact(FluidKey.of(resource), amount, action);
    }

    public long extract(FluidStack resource, Action action) {
        return extract(resource, resource.getAmount(), action);
    }

    private long extractExact(FluidKey key, long amount, Action action) {
        long storedTotal = totals.getOrDefault(key, 0L);
        long remaining = Math.min(amount, storedTotal);
        if (remaining <= 0) {
            return 0;
        }
        long removedTotal = 0;
        boolean execute = action.execute();
        for (FluidDriveHandle handle : drives.values()) {
            if (remaining <= 0) {
                break;
            }
            long removed = handle.remove(key, remaining, action);
            if (removed > 0) {
                remaining -= removed;
                removedTotal += removed;
                if (execute) {
                    totalAmount -= removed;
                    long left = totals.getOrDefault(key, 0L) - removed;
                    if (left <= 0) {
                        totals.remove(key);
                    } else {
                        totals.put(key, left);
                    }
                }
            }
        }
        if (execute && removedTotal > 0) {
            if (totalAmount < 0) {
                totalAmount = 0;
            }
            revision++;
        }
        return removedTotal;
    }

    /**
     * Extracts fluid of any stored type, used by QIO exporters. Returns the
     * actual fluid and amount, or null if nothing could be extracted.
     */
    @Nullable
    public StoredFluid extractAny(long maxAmount, Action action) {
        if (maxAmount <= 0 || totals.isEmpty()) {
            return null;
        }
        for (Map.Entry<FluidKey, Long> entry : new ArrayList<>(totals.entrySet())) {
            long want = Math.min(maxAmount, entry.getValue());
            long removed = extractExact(entry.getKey(), want, action);
            if (removed > 0) {
                // For SIMULATE getStored still reflects the pre-extraction total.
                return new StoredFluid(entry.getKey(), removed);
            }
        }
        return null;
    }

    /** Re-applies every item's contents into the aggregate after a defensive reload. */
    public void refreshFromItems() {
        // Rebuild in place so the mixin's field identity stays stable.
        List<QIODriveKey> keys = new ArrayList<>(drives.keySet());
        drives.clear();
        totals.clear();
        totalAmount = 0;
        totalCapacity = 0;
        totalTypeCapacity = 0;
        for (QIODriveKey key : keys) {
            onDriveAdded(key);
        }
    }
}
