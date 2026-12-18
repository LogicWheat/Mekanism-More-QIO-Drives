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

/**
 * Fluid drive component in Mekanism's native compact QIO form: UUID -> long mB.
 * UUIDs resolve through QIOGlobalItemLookup; the FluidKey including its data
 * components lives once in the global type cache, never inside each drive stack.
 */
public final class FluidDriveContents {
    private final DriveContents indexed;

    public static final FluidDriveContents EMPTY = new FluidDriveContents(DriveContents.EMPTY);

    /** Native DriveContents codec: compact long[] triples of UUID-high, UUID-low, amount. */
    public static final Codec<FluidDriveContents> CODEC = DriveContents.CODEC.xmap(
            FluidDriveContents::new, FluidDriveContents::driveContents);

    /** Native DriveContents stream codec: UUID (16 bytes) + VarLong per type. */
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidDriveContents> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FluidDriveContents decode(RegistryFriendlyByteBuf buffer) {
            return new FluidDriveContents(DriveContents.STREAM_CODEC.decode(buffer));
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, FluidDriveContents value) {
            DriveContents.STREAM_CODEC.encode(buffer, value.indexed);
        }
    };

    private FluidDriveContents(DriveContents indexed) {
        this.indexed = Objects.requireNonNull(indexed, "indexed");
    }

    /** Creates a compact indexed component, registering each FluidKey in Mekanism's global lookup. */
    public FluidDriveContents(List<StoredFluid> entries) {
        this(indexed(entries));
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
        return this == obj || obj instanceof FluidDriveContents other && indexed.equals(other.indexed);
    }

    @Override
    public int hashCode() {
        return indexed.hashCode();
    }
}
