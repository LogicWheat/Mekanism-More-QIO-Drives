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
import mekanism.common.attachments.qio.DriveContents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * Fluid drive component in Mekanism's native compact QIO form: UUID -> long mB.
 * UUIDs are resolved through QIOGlobalItemLookup using synthetic typed carriers;
 * the heavy FluidKey/component data lives once in the global type cache, never
 * inside each drive stack. The legacy direct-entry list is only retained for
 * client display/migration of 1.0.0 items.
 */
public final class FluidDriveContents {
    private final DriveContents indexed;
    @Nullable
    private final List<StoredFluid> legacyEntries;

    public static final FluidDriveContents EMPTY = new FluidDriveContents(DriveContents.EMPTY, null);

    /** Native DriveContents codec: compact long[] triples of UUID-high, UUID-low, amount. */
    public static final Codec<FluidDriveContents> CODEC = DriveContents.CODEC.xmap(
            contents -> new FluidDriveContents(contents, null), FluidDriveContents::driveContents);

    /** Native DriveContents stream codec: UUID (16 bytes) + VarLong per type. */
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidDriveContents> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FluidDriveContents decode(RegistryFriendlyByteBuf buffer) {
            return new FluidDriveContents(DriveContents.STREAM_CODEC.decode(buffer), null);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, FluidDriveContents value) {
            DriveContents.STREAM_CODEC.encode(buffer, value.indexed);
        }
    };

    private FluidDriveContents(DriveContents indexed, @Nullable List<StoredFluid> legacyEntries) {
        this.indexed = Objects.requireNonNull(indexed, "indexed");
        this.legacyEntries = legacyEntries;
    }

    /** Creates a compact indexed component, registering each FluidKey in Mekanism's global lookup. */
    public FluidDriveContents(List<StoredFluid> entries) {
        this(indexed(entries), null);
    }

    private static DriveContents indexed(List<StoredFluid> entries) {
        Object2LongLinkedOpenHashMap<UUID> amounts = new Object2LongLinkedOpenHashMap<>();
        if (entries != null) {
            for (StoredFluid stored : entries) {
                if (stored != null && stored.amount() > 0) {
                    UUID uuid = QIOContentTypeLookup.uuidForFluid(stored.key());
                    amounts.mergeLong(uuid, stored.amount(), FluidDriveContents::saturatedAdd);
                }
            }
        }
        return amounts.isEmpty() ? DriveContents.EMPTY : new DriveContents(amounts);
    }

    /** Client-side wrapper for a not-yet-migrated 1.0.0 component; resolves nothing through the server cache. */
    public static FluidDriveContents legacy(List<StoredFluid> entries) {
        LinkedHashMap<FluidKey, Long> merged = new LinkedHashMap<>();
        if (entries != null) {
            for (StoredFluid stored : entries) {
                if (stored != null && stored.amount() > 0) {
                    merged.merge(stored.key(), stored.amount(), FluidDriveContents::saturatedAdd);
                }
            }
        }
        List<StoredFluid> normalized = new ArrayList<>(merged.size());
        merged.forEach((key, amount) -> normalized.add(new StoredFluid(key, amount)));
        return new FluidDriveContents(DriveContents.EMPTY, List.copyOf(normalized));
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

    /** Resolves UUIDs back to exact FluidKeys through Mekanism's global lookup. */
    public List<StoredFluid> resolveFluids() {
        if (legacyEntries != null) {
            return legacyEntries;
        }
        List<StoredFluid> list = new ArrayList<>(indexed.namedItemMap().size());
        for (Object2LongMap.Entry<UUID> entry : Object2LongMaps.fastIterable(indexed.namedItemMap())) {
            FluidKey key = QIOContentTypeLookup.fluidForKey(entry.getKey());
            if (key != null && entry.getLongValue() > 0) {
                list.add(new StoredFluid(key, entry.getLongValue()));
            }
        }
        return List.copyOf(list);
    }

    public Map<FluidKey, StoredFluid> asMap() {
        LinkedHashMap<FluidKey, StoredFluid> map = new LinkedHashMap<>();
        for (StoredFluid stored : resolveFluids()) {
            map.put(stored.key(), stored);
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
            for (StoredFluid stored : legacyEntries) {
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
        return obj instanceof FluidDriveContents other
                && indexed.equals(other.indexed)
                && Objects.equals(legacyEntries, other.legacyEntries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(indexed, legacyEntries);
    }
}
