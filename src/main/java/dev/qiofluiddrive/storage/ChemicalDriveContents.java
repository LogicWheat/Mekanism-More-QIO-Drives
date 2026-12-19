package dev.qiofluiddrive.storage;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import mekanism.api.chemical.Chemical;
import mekanism.common.attachments.qio.DriveContents;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Chemical drive component in Mekanism's native compact QIO form: UUID -> long mB.
 * Chemical types are registered once in QIOGlobalItemLookup; drives only store
 * the compact UUID index and never duplicate chemical type data.
 */
public final class ChemicalDriveContents {
    private final DriveContents indexed;

    public static final ChemicalDriveContents EMPTY = new ChemicalDriveContents(DriveContents.EMPTY);

    public static final Codec<ChemicalDriveContents> CODEC = DriveContents.CODEC.xmap(
            ChemicalDriveContents::new, ChemicalDriveContents::driveContents);

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalDriveContents> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ChemicalDriveContents decode(RegistryFriendlyByteBuf buffer) {
            return new ChemicalDriveContents(DriveContents.STREAM_CODEC.decode(buffer));
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, ChemicalDriveContents value) {
            DriveContents.STREAM_CODEC.encode(buffer, value.indexed);
        }
    };

    private ChemicalDriveContents(DriveContents indexed) {
        this.indexed = Objects.requireNonNull(indexed, "indexed");
    }

    public ChemicalDriveContents(List<StoredChemical> entries) {
        this(indexed(entries));
    }

    private static DriveContents indexed(List<StoredChemical> entries) {
        Object2LongLinkedOpenHashMap<UUID> amounts = new Object2LongLinkedOpenHashMap<>();
        if (entries != null) {
            for (StoredChemical stored : entries) {
                if (stored != null && stored.amount() > 0) {
                    UUID uuid = QIOContentTypeLookup.uuidForChemical(stored.chemical());
                    amounts.mergeLong(uuid, stored.amount(), ChemicalDriveContents::saturatedAdd);
                }
            }
        }
        return amounts.isEmpty() ? DriveContents.EMPTY : new DriveContents(amounts);
    }

    public DriveContents driveContents() {
        return indexed;
    }

    public Map<UUID, Long> uuidAmounts() {
        LinkedHashMap<UUID, Long> result = new LinkedHashMap<>();
        for (Object2LongMap.Entry<UUID> entry : Object2LongMaps.fastIterable(indexed.namedItemMap())) {
            result.put(entry.getKey(), entry.getLongValue());
        }
        return result;
    }

    public List<StoredChemical> resolveChemicals() {
        List<StoredChemical> list = new ArrayList<>(indexed.namedItemMap().size());
        for (Object2LongMap.Entry<UUID> entry : Object2LongMaps.fastIterable(indexed.namedItemMap())) {
            Holder<Chemical> chemical = QIOContentTypeLookup.chemicalForKey(entry.getKey());
            if (chemical != null && ChemicalStoragePolicy.isAllowed(chemical) && entry.getLongValue() > 0) {
                list.add(new StoredChemical(chemical, entry.getLongValue()));
            }
        }
        return List.copyOf(list);
    }

    /** Removes disallowed (radioactive) legacy entries from the persisted UUID index; unknown UUIDs are preserved. */
    public ChemicalDriveContents withoutDisallowed() {
        Object2LongLinkedOpenHashMap<UUID> kept = new Object2LongLinkedOpenHashMap<>();
        boolean changed = false;
        for (Object2LongMap.Entry<UUID> entry : Object2LongMaps.fastIterable(indexed.namedItemMap())) {
            Holder<Chemical> chemical = QIOContentTypeLookup.chemicalForKey(entry.getKey());
            if (chemical != null && !ChemicalStoragePolicy.isAllowed(chemical)) {
                changed = true;
                continue;
            }
            kept.put(entry.getKey(), entry.getLongValue());
        }
        if (!changed) {
            return this;
        }
        return kept.isEmpty() ? EMPTY : new ChemicalDriveContents(new DriveContents(kept));
    }

    public Map<Holder<Chemical>, StoredChemical> asMap() {
        LinkedHashMap<Holder<Chemical>, StoredChemical> map = new LinkedHashMap<>();
        for (StoredChemical stored : resolveChemicals()) {
            map.put(stored.chemical(), stored);
        }
        return map;
    }

    public boolean isEmpty() {
        return indexed.namedItemMap().isEmpty();
    }

    public int typeCount() {
        return indexed.namedItemMap().size();
    }

    public long totalAmount() {
        long total = 0;
        for (Object2LongMap.Entry<UUID> entry : Object2LongMaps.fastIterable(indexed.namedItemMap())) {
            total += entry.getLongValue();
            if (total < 0) {
                return Long.MAX_VALUE;
            }
        }
        return total;
    }

    private static long saturatedAdd(long a, long b) {
        long result = a + b;
        return result < 0 ? Long.MAX_VALUE : result;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof ChemicalDriveContents other && indexed.equals(other.indexed);
    }

    @Override
    public int hashCode() {
        return indexed.hashCode();
    }
}
