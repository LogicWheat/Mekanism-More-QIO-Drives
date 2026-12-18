package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.qio.FluidNetworkSnapshot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record FluidStatePayload(FluidNetworkSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<FluidStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "fluid_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStatePayload> STREAM_CODEC =
            FluidNetworkSnapshot.STREAM_CODEC.map(FluidStatePayload::new, FluidStatePayload::snapshot);

    @Override
    public Type<FluidStatePayload> type() {
        return TYPE;
    }
}
