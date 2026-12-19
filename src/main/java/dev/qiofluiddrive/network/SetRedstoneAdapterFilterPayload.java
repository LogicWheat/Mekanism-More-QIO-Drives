package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/** Client-to-server drag/drop of a fluid or chemical onto a QIO Redstone Adapter's filter slot. */
public record SetRedstoneAdapterFilterPayload(BlockPos pos, int kind, FluidStack fluid, ChemicalStack chemical)
        implements CustomPacketPayload {
    public static final int KIND_FLUID = 0;
    public static final int KIND_CHEMICAL = 1;

    public static final Type<SetRedstoneAdapterFilterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "set_redstone_adapter_filter"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SetRedstoneAdapterFilterPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, SetRedstoneAdapterFilterPayload::pos,
                    ByteBufCodecs.VAR_INT, SetRedstoneAdapterFilterPayload::kind,
                    FluidStack.OPTIONAL_STREAM_CODEC, SetRedstoneAdapterFilterPayload::fluid,
                    ChemicalStack.OPTIONAL_STREAM_CODEC, SetRedstoneAdapterFilterPayload::chemical,
                    SetRedstoneAdapterFilterPayload::new);

    public static SetRedstoneAdapterFilterPayload fluid(BlockPos pos, FluidStack fluid) {
        return new SetRedstoneAdapterFilterPayload(pos, KIND_FLUID, fluid, ChemicalStack.EMPTY);
    }

    public static SetRedstoneAdapterFilterPayload chemical(BlockPos pos, ChemicalStack chemical) {
        return new SetRedstoneAdapterFilterPayload(pos, KIND_CHEMICAL, FluidStack.EMPTY, chemical);
    }

    @Override
    public Type<SetRedstoneAdapterFilterPayload> type() {
        return TYPE;
    }
}
