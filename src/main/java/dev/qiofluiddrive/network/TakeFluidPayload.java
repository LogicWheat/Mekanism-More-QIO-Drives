package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/** Left-click on a QIO fluid grid entry: fill the held container or take a filled bucket. */
public record TakeFluidPayload(FluidStack fluid) implements CustomPacketPayload {
    public static final Type<TakeFluidPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "take_fluid"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TakeFluidPayload> STREAM_CODEC =
            StreamCodec.composite(FluidStack.STREAM_CODEC, TakeFluidPayload::fluid, TakeFluidPayload::new);

    @Override
    public Type<TakeFluidPayload> type() {
        return TYPE;
    }
}
