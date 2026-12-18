package dev.qiofluiddrive.port;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FluidFilterSnapshot(List<FluidFilter> filters) {
    public static final FluidFilterSnapshot EMPTY = new FluidFilterSnapshot(List.of());

    public static final Codec<FluidFilterSnapshot> CODEC = FluidFilter.CODEC.listOf()
            .xmap(FluidFilterSnapshot::new, FluidFilterSnapshot::filters);

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidFilterSnapshot> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public FluidFilterSnapshot {
        filters = filters == null ? List.of() : filters.stream()
                .filter(filter -> filter != null && !filter.fluid().isEmpty())
                .limit(FluidFilter.MAX_FILTERS)
                .toList();
    }
}
