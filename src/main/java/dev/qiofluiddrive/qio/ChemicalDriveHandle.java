package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.storage.ChemicalDriveContents;
import dev.qiofluiddrive.storage.ChemicalDriveItem;
import dev.qiofluiddrive.storage.ChemicalDriveTier;
import dev.qiofluiddrive.storage.StoredChemical;
import dev.qiofluiddrive.storage.ChemicalStoragePolicy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mekanism.api.Action;
import mekanism.api.chemical.Chemical;
import mekanism.common.content.qio.QIODriveData.QIODriveKey;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Live item-backed view of one chemical drive in a QIO Drive Array slot. */
final class ChemicalDriveHandle {
    private final QIODriveKey key;
    private final ItemStack stack;
    private final ChemicalDriveTier tier;
    private final LinkedHashMap<Holder<Chemical>, Long> amounts = new LinkedHashMap<>();
    private long totalAmount;

    private ChemicalDriveHandle(QIODriveKey key, ItemStack stack, ChemicalDriveItem item) {
        this.key = key;
        this.stack = stack;
        this.tier = item.getChemicalTier();
        for (StoredChemical stored : item.getContents(stack).resolveChemicals()) {
            if (amounts.put(stored.chemical(), stored.amount()) == null) {
                totalAmount = saturatedAdd(totalAmount, stored.amount());
            }
        }
        if (totalAmount > tier.getCapacityMb()) {
            trimToCapacity();
        }
    }

    @Nullable
    static ChemicalDriveHandle create(QIODriveKey key) {
        ItemStack stack = key.getDriveStack();
        if (stack.getItem() instanceof ChemicalDriveItem item) {
            return new ChemicalDriveHandle(key, stack, item);
        }
        return null;
    }

    ChemicalDriveTier tier() {
        return tier;
    }

    long getCapacity() {
        return tier.getCapacityMb();
    }

    int getTypeCapacity() {
        return tier.getTypeCapacity();
    }

    long getTotalAmount() {
        return totalAmount;
    }

    long getRemainingCapacity() {
        return Math.max(0L, getCapacity() - totalAmount);
    }

    int getTypeCount() {
        return amounts.size();
    }

    long getStored(Holder<Chemical> chemical) {
        return amounts.getOrDefault(chemical, 0L);
    }

    Map<Holder<Chemical>, Long> view() {
        return amounts;
    }

    long add(Holder<Chemical> chemical, long amount, Action action) {
        if (amount <= 0 || !ChemicalStoragePolicy.isAllowed(chemical)) {
            return 0;
        }
        long stored = getStored(chemical);
        long free = getRemainingCapacity();
        if (free == 0 || (stored == 0 && amounts.size() >= getTypeCapacity())) {
            return 0;
        }
        long toAdd = Math.min(amount, free);
        if (action.execute()) {
            amounts.put(chemical, saturatedAdd(stored, toAdd));
            totalAmount = saturatedAdd(totalAmount, toAdd);
            persist();
        }
        return toAdd;
    }

    long remove(Holder<Chemical> chemical, long amount, Action action) {
        if (amount <= 0) {
            return 0;
        }
        long stored = getStored(chemical);
        long removed = Math.min(stored, amount);
        if (removed == 0) {
            return 0;
        }
        if (action.execute()) {
            long remaining = stored - removed;
            if (remaining == 0) {
                amounts.remove(chemical);
            } else {
                amounts.put(chemical, remaining);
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
        List<StoredChemical> list = new ArrayList<>(amounts.size());
        for (Map.Entry<Holder<Chemical>, Long> entry : amounts.entrySet()) {
            if (entry.getValue() > 0) {
                list.add(new StoredChemical(entry.getKey(), entry.getValue()));
            }
        }
        stack.set(ModDataComponents.CHEMICAL_CONTENTS.get(),
                list.isEmpty() ? ChemicalDriveContents.EMPTY : new ChemicalDriveContents(list));
        key.holder().onDataUpdate();
    }

    private static long saturatedAdd(long a, long b) {
        long result = a + b;
        return result < 0 ? Long.MAX_VALUE : result;
    }
}
