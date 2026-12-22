package dev.qiodrive.network;

import dev.qiodrive.QIODrive;
import dev.qiodrive.port.ChemicalFilterSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ChemicalFiltersSyncPayload(BlockPos pos, ChemicalFilterSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<ChemicalFiltersSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIODrive.NAMESPACE, "chemical_filters_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalFiltersSyncPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, ChemicalFiltersSyncPayload::pos,
                    ChemicalFilterSnapshot.STREAM_CODEC, ChemicalFiltersSyncPayload::snapshot,
                    ChemicalFiltersSyncPayload::new);

    @Override
    public Type<ChemicalFiltersSyncPayload> type() {
        return TYPE;
    }
}
