package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record FluidFiltersSyncPayload(BlockPos pos, FluidFilterSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<FluidFiltersSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "fluid_filters_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidFiltersSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, FluidFiltersSyncPayload::pos,
                    FluidFilterSnapshot.STREAM_CODEC, FluidFiltersSyncPayload::snapshot,
                    FluidFiltersSyncPayload::new);

    @Override
    public Type<FluidFiltersSyncPayload> type() {
        return TYPE;
    }
}
