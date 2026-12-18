package dev.qiofluiddrive.qio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.qiofluiddrive.storage.StoredChemical;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Immutable, registry-aware view of one frequency's chemical storage. */
public record ChemicalFrequencySnapshot(long totalAmount, long totalCapacity, long typeCapacity,
        int typeCount, long revision, List<StoredChemical> chemicals) {
    public static final ChemicalFrequencySnapshot EMPTY = new ChemicalFrequencySnapshot(0, 0, 0, 0, 0, List.of());

    public static final Codec<ChemicalFrequencySnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("total_amount").forGetter(ChemicalFrequencySnapshot::totalAmount),
            Codec.LONG.fieldOf("total_capacity").forGetter(ChemicalFrequencySnapshot::totalCapacity),
            Codec.LONG.fieldOf("type_capacity").forGetter(ChemicalFrequencySnapshot::typeCapacity),
            Codec.INT.fieldOf("type_count").forGetter(ChemicalFrequencySnapshot::typeCount),
            Codec.LONG.fieldOf("revision").forGetter(ChemicalFrequencySnapshot::revision),
            StoredChemical.CODEC.listOf().fieldOf("chemicals").forGetter(ChemicalFrequencySnapshot::chemicals)
    ).apply(instance, ChemicalFrequencySnapshot::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalFrequencySnapshot> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public ChemicalFrequencySnapshot {
        chemicals = chemicals == null ? List.of() : List.copyOf(chemicals);
    }

    public static ChemicalFrequencySnapshot of(ChemicalFrequencyStorage storage) {
        if (storage == null) {
            return EMPTY;
        }
        return new ChemicalFrequencySnapshot(storage.getTotalAmount(), storage.getTotalCapacity(), storage.getTypeCapacity(),
                storage.getTypeCount(), storage.getRevision(), storage.snapshot());
    }
}
