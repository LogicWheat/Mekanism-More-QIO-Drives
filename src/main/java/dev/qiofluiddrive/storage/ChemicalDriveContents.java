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
import org.jetbrains.annotations.Nullable;

/**
 * Chemical drive component in Mekanism's native compact QIO form: UUID -> long mB.
 * Chemical types are registered once in QIOGlobalItemLookup; the legacy direct
 * list is only retained for client display/migration of 1.0.0 items.
 */
public final class ChemicalDriveContents {
    private final DriveContents indexed;
    @Nullable
    private final List<StoredChemical> legacyEntries;

    public static final ChemicalDriveContents EMPTY = new ChemicalDriveContents(DriveContents.EMPTY, null);

    public static final Codec<ChemicalDriveContents> CODEC = DriveContents.CODEC.xmap(
            contents -> new ChemicalDriveContents(contents, null), ChemicalDriveContents::driveContents);

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalDriveContents> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ChemicalDriveContents decode(RegistryFriendlyByteBuf buffer) {
            return new ChemicalDriveContents(DriveContents.STREAM_CODEC.decode(buffer), null);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, ChemicalDriveContents value) {
            DriveContents.STREAM_CODEC.encode(buffer, value.indexed);
        }
    };

    private ChemicalDriveContents(DriveContents indexed, @Nullable List<StoredChemical> legacyEntries) {
        this.indexed = Objects.requireNonNull(indexed, "indexed");
        this.legacyEntries = legacyEntries;
    }

    public ChemicalDriveContents(List<StoredChemical> entries) {
        this(indexed(entries), null);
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

    public static ChemicalDriveContents legacy(List<StoredChemical> entries) {
        LinkedHashMap<Holder<Chemical>, Long> merged = new LinkedHashMap<>();
        if (entries != null) {
            for (StoredChemical stored : entries) {
                if (stored != null && stored.amount() > 0) {
                    merged.merge(stored.chemical(), stored.amount(), ChemicalDriveContents::saturatedAdd);
                }
            }
        }
        List<StoredChemical> normalized = new ArrayList<>(merged.size());
        merged.forEach((chemical, amount) -> normalized.add(new StoredChemical(chemical, amount)));
        return new ChemicalDriveContents(DriveContents.EMPTY, List.copyOf(normalized));
    }

    public boolean isLegacy() {
        return legacyEntries != null;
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
        if (legacyEntries != null) {
            return legacyEntries;
        }
        List<StoredChemical> list = new ArrayList<>(indexed.namedItemMap().size());
        for (Object2LongMap.Entry<UUID> entry : Object2LongMaps.fastIterable(indexed.namedItemMap())) {
            Holder<Chemical> chemical = QIOContentTypeLookup.chemicalForKey(entry.getKey());
            if (chemical != null && entry.getLongValue() > 0) {
                list.add(new StoredChemical(chemical, entry.getLongValue()));
            }
        }
        return List.copyOf(list);
    }

    public Map<Holder<Chemical>, StoredChemical> asMap() {
        LinkedHashMap<Holder<Chemical>, StoredChemical> map = new LinkedHashMap<>();
        for (StoredChemical stored : resolveChemicals()) {
            map.put(stored.chemical(), stored);
        }
        return map;
    }

    public boolean isEmpty() {
        return typeCount() == 0;
    }

    public int typeCount() {
        return legacyEntries != null ? legacyEntries.size() : indexed.namedItemMap().size();
    }

    public long totalAmount() {
        long total = 0;
        if (legacyEntries != null) {
            for (StoredChemical stored : legacyEntries) {
                total += stored.amount();
                if (total < 0) {
                    return Long.MAX_VALUE;
                }
            }
            return total;
        }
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
        if (this == obj) {
            return true;
        }
        return obj instanceof ChemicalDriveContents other
                && indexed.equals(other.indexed)
                && Objects.equals(legacyEntries, other.legacyEntries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(indexed, legacyEntries);
    }
}
