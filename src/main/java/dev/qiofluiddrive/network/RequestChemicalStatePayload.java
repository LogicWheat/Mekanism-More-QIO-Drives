package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RequestChemicalStatePayload() implements CustomPacketPayload {
    public static final RequestChemicalStatePayload INSTANCE = new RequestChemicalStatePayload();
    public static final Type<RequestChemicalStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "request_chemical_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestChemicalStatePayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<RequestChemicalStatePayload> type() {
        return TYPE;
    }
}
