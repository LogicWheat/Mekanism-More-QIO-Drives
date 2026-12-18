package dev.qiofluiddrive.qio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.qiofluiddrive.storage.StoredFluid;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Immutable, registry-aware view of one frequency's fluid storage. */
public record FluidNetworkSnapshot(long totalAmount, long totalCapacity, long typeCapacity,
        int typeCount, long revision, List<StoredFluid> fluids) {

    public static final FluidNetworkSnapshot EMPTY = new FluidNetworkSnapshot(0, 0, 0, 0, 0, List.of());

    public static final Codec<FluidNetworkSnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("total_amount").forGetter(FluidNetworkSnapshot::totalAmount),
            Codec.LONG.fieldOf("total_capacity").forGetter(FluidNetworkSnapshot::totalCapacity),
            Codec.LONG.fieldOf("type_capacity").forGetter(FluidNetworkSnapshot::typeCapacity),
            Codec.INT.fieldOf("type_count").forGetter(FluidNetworkSnapshot::typeCount),
            Codec.LONG.fieldOf("revision").forGetter(FluidNetworkSnapshot::revision),
            StoredFluid.CODEC.listOf().fieldOf("fluids").forGetter(FluidNetworkSnapshot::fluids)
    ).apply(instance, FluidNetworkSnapshot::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidNetworkSnapshot> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public FluidNetworkSnapshot {
        fluids = fluids == null ? List.of() : List.copyOf(fluids);
    }

    public static FluidNetworkSnapshot of(FluidFrequencyStorage storage) {
        if (storage == null) {
            return EMPTY;
        }
        return new FluidNetworkSnapshot(storage.getTotalAmount(), storage.getTotalCapacity(), storage.getTypeCapacity(),
                storage.getTypeCount(), storage.getRevision(), storage.snapshot());
    }
}
