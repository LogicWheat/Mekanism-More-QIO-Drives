package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Left-click on a QIO chemical entry while holding a dropper/chemical tank. */
public record TakeChemicalPayload(ChemicalStack chemical) implements CustomPacketPayload {
    public static final Type<TakeChemicalPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "take_chemical"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TakeChemicalPayload> STREAM_CODEC =
            StreamCodec.composite(ChemicalStack.STREAM_CODEC, TakeChemicalPayload::chemical, TakeChemicalPayload::new);

    @Override
    public Type<TakeChemicalPayload> type() {
        return TYPE;
    }
}
