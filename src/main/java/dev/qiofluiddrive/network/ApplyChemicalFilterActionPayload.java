package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.port.FluidPortActions;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ApplyChemicalFilterActionPayload(BlockPos pos, int action, int index, ChemicalStack chemical)
        implements CustomPacketPayload {
    public static final Type<ApplyChemicalFilterActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "apply_chemical_filter_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ApplyChemicalFilterActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, ApplyChemicalFilterActionPayload::pos,
                    ByteBufCodecs.VAR_INT, ApplyChemicalFilterActionPayload::action,
                    ByteBufCodecs.VAR_INT, ApplyChemicalFilterActionPayload::index,
                    ChemicalStack.OPTIONAL_STREAM_CODEC, ApplyChemicalFilterActionPayload::chemical,
                    ApplyChemicalFilterActionPayload::new);

    public static ApplyChemicalFilterActionPayload add(BlockPos pos, ChemicalStack chemical) {
        return new ApplyChemicalFilterActionPayload(pos, FluidPortActions.ADD.ordinal(), -1, chemical);
    }

    public static ApplyChemicalFilterActionPayload remove(BlockPos pos, int index) {
        return new ApplyChemicalFilterActionPayload(pos, FluidPortActions.REMOVE.ordinal(), index, ChemicalStack.EMPTY);
    }

    public static ApplyChemicalFilterActionPayload set(BlockPos pos, int index, ChemicalStack chemical) {
        return new ApplyChemicalFilterActionPayload(pos, FluidPortActions.SET.ordinal(), index, chemical);
    }

    public static ApplyChemicalFilterActionPayload toggle(BlockPos pos, int index) {
        return new ApplyChemicalFilterActionPayload(pos, FluidPortActions.TOGGLE.ordinal(), index, ChemicalStack.EMPTY);
    }

    @Override
    public Type<ApplyChemicalFilterActionPayload> type() {
        return TYPE;
    }
}
