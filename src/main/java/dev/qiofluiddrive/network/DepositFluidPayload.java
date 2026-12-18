package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Sent on right-click with a fluid-containing cursor stack over a QIO dashboard. */
public record DepositFluidPayload() implements CustomPacketPayload {
    public static final DepositFluidPayload INSTANCE = new DepositFluidPayload();
    public static final Type<DepositFluidPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "deposit_fluid"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DepositFluidPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<DepositFluidPayload> type() {
        return TYPE;
    }
}
