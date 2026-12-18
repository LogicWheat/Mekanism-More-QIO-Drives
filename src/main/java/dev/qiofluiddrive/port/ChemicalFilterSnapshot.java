package dev.qiofluiddrive.port;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ChemicalFilterSnapshot(List<ChemicalFilter> filters) {
    public static final ChemicalFilterSnapshot EMPTY = new ChemicalFilterSnapshot(List.of());

    public static final Codec<ChemicalFilterSnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ChemicalFilter.CODEC.listOf().fieldOf("filters").forGetter(ChemicalFilterSnapshot::filters)
    ).apply(instance, ChemicalFilterSnapshot::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalFilterSnapshot> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public ChemicalFilterSnapshot {
        filters = filters == null ? List.of() : List.copyOf(filters);
    }
}
