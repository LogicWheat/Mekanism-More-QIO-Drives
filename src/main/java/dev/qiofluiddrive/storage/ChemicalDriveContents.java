package dev.qiofluiddrive.storage;

import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import java.util.List;
import mekanism.api.chemical.Chemical;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Immutable item-component payload persisted on every chemical drive. */
public record ChemicalDriveContents(List<StoredChemical> chemicals) {
    public static final ChemicalDriveContents EMPTY = new ChemicalDriveContents(List.of());

    public static final Codec<ChemicalDriveContents> CODEC = StoredChemical.CODEC.listOf()
            .xmap(ChemicalDriveContents::new, ChemicalDriveContents::chemicals);

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalDriveContents> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public ChemicalDriveContents {
        LinkedHashMap<Holder<Chemical>, Long> merged = new LinkedHashMap<>();
        if (chemicals != null) {
            for (StoredChemical stored : chemicals) {
                if (stored != null && stored.amount() > 0) {
                    merged.merge(stored.chemical(), stored.amount(), ChemicalDriveContents::saturatedAdd);
                }
            }
        }
        chemicals = merged.entrySet().stream()
                .map(entry -> new StoredChemical(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static long saturatedAdd(long a, long b) {
        long result = a + b;
        return result < 0 ? Long.MAX_VALUE : result;
    }

    public boolean isEmpty() {
        return chemicals.isEmpty();
    }

    public int typeCount() {
        return chemicals.size();
    }

    public long totalAmount() {
        long total = 0;
        for (StoredChemical stored : chemicals) {
            total += stored.amount();
            if (total < 0) {
                return Long.MAX_VALUE;
            }
        }
        return total;
    }

    public LinkedHashMap<Holder<Chemical>, StoredChemical> asMap() {
        LinkedHashMap<Holder<Chemical>, StoredChemical> map = new LinkedHashMap<>(chemicals.size());
        for (StoredChemical stored : chemicals) {
            map.put(stored.chemical(), stored);
        }
        return map;
    }
}
