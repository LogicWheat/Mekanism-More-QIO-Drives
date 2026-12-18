package dev.qiofluiddrive.storage;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable item-component payload persisted on every fluid drive. Keeping the
 * contents on the drive itself means pulling a drive out of an array, moving
 * it between dimensions, or upgrading it cannot strand fluid in a global map.
 */
public record FluidDriveContents(List<StoredFluid> fluids) {

    public static final FluidDriveContents EMPTY = new FluidDriveContents(List.of());

    public static final Codec<FluidDriveContents> CODEC = StoredFluid.CODEC.listOf()
            .xmap(FluidDriveContents::new, FluidDriveContents::fluids);

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidDriveContents> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public FluidDriveContents {
        // Defensive normalization: merge duplicate entries and drop non-positive ones.
        LinkedHashMap<FluidKey, Long> merged = new LinkedHashMap<>();
        if (fluids != null) {
            for (StoredFluid stored : fluids) {
                if (stored != null && stored.amount() > 0) {
                    merged.merge(stored.key(), stored.amount(), FluidDriveContents::saturatingAdd);
                }
            }
        }
        fluids = merged.entrySet().stream()
                .map(entry -> new StoredFluid(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static long saturatingAdd(long a, long b) {
        long result = a + b;
        return result < 0 ? Long.MAX_VALUE : result;
    }

    public boolean isEmpty() {
        return fluids.isEmpty();
    }

    public int typeCount() {
        return fluids.size();
    }

    public long totalAmount() {
        long total = 0;
        for (StoredFluid stored : fluids) {
            total += stored.amount();
            if (total < 0) {
                return Long.MAX_VALUE;
            }
        }
        return total;
    }

    public Map<FluidKey, StoredFluid> asMap() {
        LinkedHashMap<FluidKey, StoredFluid> map = new LinkedHashMap<>(fluids.size());
        for (StoredFluid stored : fluids) {
            map.put(stored.key(), stored);
        }
        return map;
    }
}
