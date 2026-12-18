package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Right-click with a dropper or chemical tank over a QIO dashboard. */
public record DepositChemicalPayload() implements CustomPacketPayload {
    public static final DepositChemicalPayload INSTANCE = new DepositChemicalPayload();
    public static final Type<DepositChemicalPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "deposit_chemical"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DepositChemicalPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<DepositChemicalPayload> type() {
        return TYPE;
    }
}
