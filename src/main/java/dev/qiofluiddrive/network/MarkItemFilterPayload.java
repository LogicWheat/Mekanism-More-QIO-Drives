package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record MarkItemFilterPayload(BlockPos pos, ItemStack stack) implements CustomPacketPayload {
    public static final Type<MarkItemFilterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "mark_item_filter"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MarkItemFilterPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, MarkItemFilterPayload::pos,
                    ItemStack.OPTIONAL_STREAM_CODEC, MarkItemFilterPayload::stack,
                    MarkItemFilterPayload::new);

    @Override
    public Type<MarkItemFilterPayload> type() {
        return TYPE;
    }
}
