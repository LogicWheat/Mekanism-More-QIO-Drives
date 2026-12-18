package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.port.FluidPortActions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public record ApplyFluidFilterActionPayload(BlockPos pos, int action, FluidStack fluid, int index)
        implements CustomPacketPayload {
    public static final Type<ApplyFluidFilterActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "apply_fluid_filter_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ApplyFluidFilterActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, ApplyFluidFilterActionPayload::pos,
                    ByteBufCodecs.VAR_INT, ApplyFluidFilterActionPayload::action,
                    FluidStack.OPTIONAL_STREAM_CODEC, ApplyFluidFilterActionPayload::fluid,
                    ByteBufCodecs.VAR_INT, ApplyFluidFilterActionPayload::index,
                    ApplyFluidFilterActionPayload::new);

    public static ApplyFluidFilterActionPayload add(BlockPos pos, FluidStack fluid) {
        return new ApplyFluidFilterActionPayload(pos, FluidPortActions.ADD.ordinal(), fluid, -1);
    }

    public static ApplyFluidFilterActionPayload remove(BlockPos pos, int index) {
        return new ApplyFluidFilterActionPayload(pos, FluidPortActions.REMOVE.ordinal(), FluidStack.EMPTY, index);
    }

    public static ApplyFluidFilterActionPayload set(BlockPos pos, int index, FluidStack fluid) {
        return new ApplyFluidFilterActionPayload(pos, FluidPortActions.SET.ordinal(), fluid, index);
    }

    public static ApplyFluidFilterActionPayload toggle(BlockPos pos, int index) {
        return new ApplyFluidFilterActionPayload(pos, FluidPortActions.TOGGLE.ordinal(), FluidStack.EMPTY, index);
    }

    @Override
    public Type<ApplyFluidFilterActionPayload> type() {
        return TYPE;
    }
}
