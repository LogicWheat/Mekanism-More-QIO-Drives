package dev.qiodrive.qio;

import dev.qiodrive.storage.StoredChemical;
import dev.qiodrive.storage.ChemicalStoragePolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mekanism.api.Action;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.content.qio.QIODriveData.QIODriveKey;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Nullable;

/** Chemical inventory aggregated across chemical drives attached to one QIO frequency. */
public final class ChemicalFrequencyStorage {
    private final QIOFrequency frequency;
    private final LinkedHashMap<QIODriveKey, ChemicalDriveHandle> drives = new LinkedHashMap<>();
    private final LinkedHashMap<Holder<Chemical>, Long> totals = new LinkedHashMap<>();
    private long totalAmount;
    private long totalCapacity;
    private long totalTypeCapacity;
    private long revision;

    public ChemicalFrequencyStorage(QIOFrequency frequency) {
        this.frequency = frequency;
    }

    public void onDriveAdded(QIODriveKey key) {
        removeHandle(key);
        ChemicalDriveHandle handle = ChemicalDriveHandle.create(key);
        if (handle == null) {
            return;
        }
        drives.put(key, handle);
        recomputeCapacities();
        for (Map.Entry<Holder<Chemical>, Long> entry : handle.view().entrySet()) {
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
        ChemicalDriveHandle handle = drives.remove(key);
        if (handle == null) {
            return false;
        }
        recomputeCapacities();
        for (Map.Entry<Holder<Chemical>, Long> entry : handle.view().entrySet()) {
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
        for (ChemicalDriveHandle handle : drives.values()) {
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

    public long getStored(ChemicalStack stack) {
        return stack.isEmpty() ? 0 : totals.getOrDefault(stack.getChemicalHolder(), 0L);
    }

    public List<StoredChemical> snapshot() {
        List<StoredChemical> list = new ArrayList<>(totals.size());
        for (Map.Entry<Holder<Chemical>, Long> entry : totals.entrySet()) {
            if (entry.getValue() > 0) {
                list.add(new StoredChemical(entry.getKey(), entry.getValue()));
            }
        }
        return Collections.unmodifiableList(list);
    }

    public long insert(ChemicalStack resource, long amount, Action action) {
        if (resource.isEmpty() || amount <= 0 || drives.isEmpty() || totalAmount >= totalCapacity) {
            return 0;
        }
        Holder<Chemical> chemical = resource.getChemicalHolder();
        if (!totals.containsKey(chemical) && totals.size() >= totalTypeCapacity) {
            return 0;
        }
        long remaining = Math.min(amount, totalCapacity - totalAmount);
        long inserted = 0;
        boolean execute = action.execute();
        for (ChemicalDriveHandle handle : drives.values()) {
            if (remaining <= 0) {
                break;
            }
            long added = handle.add(chemical, remaining, action);
            if (added > 0) {
                remaining -= added;
                inserted += added;
                if (execute) {
                    totalAmount += added;
                    totals.merge(chemical, added, Long::sum);
                }
            }
        }
        if (execute && inserted > 0) {
            revision++;
        }
        return inserted;
    }

    public long insert(ChemicalStack resource, Action action) {
        return insert(resource, resource.getAmount(), action);
    }

    public long extract(ChemicalStack resource, long amount, Action action) {
        if (resource.isEmpty() || amount <= 0 || totals.isEmpty()) {
            return 0;
        }
        return extractExact(resource.getChemicalHolder(), amount, action);
    }

    public long extract(ChemicalStack resource, Action action) {
        return extract(resource, resource.getAmount(), action);
    }

    private long extractExact(Holder<Chemical> chemical, long amount, Action action) {
        long storedTotal = totals.getOrDefault(chemical, 0L);
        long remaining = Math.min(amount, storedTotal);
        if (remaining <= 0) {
            return 0;
        }
        long removedTotal = 0;
        boolean execute = action.execute();
        for (ChemicalDriveHandle handle : drives.values()) {
            if (remaining <= 0) {
                break;
            }
            long removed = handle.remove(chemical, remaining, action);
            if (removed > 0) {
                remaining -= removed;
                removedTotal += removed;
                if (execute) {
                    totalAmount -= removed;
                    long left = totals.getOrDefault(chemical, 0L) - removed;
                    if (left <= 0) {
                        totals.remove(chemical);
                    } else {
                        totals.put(chemical, left);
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

    @Nullable
    public StoredChemical extractAny(long maxAmount, Action action) {
        if (maxAmount <= 0 || totals.isEmpty()) {
            return null;
        }
        for (Map.Entry<Holder<Chemical>, Long> entry : new ArrayList<>(totals.entrySet())) {
            long want = Math.min(maxAmount, entry.getValue());
            long removed = extractExact(entry.getKey(), want, action);
            if (removed > 0) {
                return new StoredChemical(entry.getKey(), removed);
            }
        }
        return null;
    }
}
