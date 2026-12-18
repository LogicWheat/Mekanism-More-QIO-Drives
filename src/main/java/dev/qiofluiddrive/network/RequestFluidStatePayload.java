package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RequestFluidStatePayload() implements CustomPacketPayload {
    public static final RequestFluidStatePayload INSTANCE = new RequestFluidStatePayload();
    public static final Type<RequestFluidStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "request_fluid_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestFluidStatePayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<RequestFluidStatePayload> type() {
        return TYPE;
    }
}
