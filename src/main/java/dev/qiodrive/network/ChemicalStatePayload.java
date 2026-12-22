package dev.qiodrive.network;

import dev.qiodrive.QIODrive;
import dev.qiodrive.qio.ChemicalFrequencySnapshot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ChemicalStatePayload(ChemicalFrequencySnapshot snapshot) implements CustomPacketPayload {
    public static final Type<ChemicalStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIODrive.NAMESPACE, "chemical_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalStatePayload> STREAM_CODEC =
            ChemicalFrequencySnapshot.STREAM_CODEC.map(ChemicalStatePayload::new, ChemicalStatePayload::snapshot);

    @Override
    public Type<ChemicalStatePayload> type() {
        return TYPE;
    }
}
