package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RequestFluidFiltersPayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<RequestFluidFiltersPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "request_fluid_filters"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestFluidFiltersPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, RequestFluidFiltersPayload::pos, RequestFluidFiltersPayload::new);

    @Override
    public Type<RequestFluidFiltersPayload> type() {
        return TYPE;
    }
}
