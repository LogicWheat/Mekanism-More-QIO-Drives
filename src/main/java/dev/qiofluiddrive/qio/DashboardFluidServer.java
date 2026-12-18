package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.network.DepositFluidPayload;
import dev.qiofluiddrive.network.FluidStatePayload;
import dev.qiofluiddrive.network.RequestFluidStatePayload;
import dev.qiofluiddrive.network.TakeFluidPayload;
import dev.qiofluiddrive.storage.FluidKey;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.api.Action;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/** Server-authoritative dashboard fluid actions. Never trusts client item stacks. */
public final class DashboardFluidServer {
    private DashboardFluidServer() {
    }

    @Nullable
    public static QIOFrequency getOpenFrequency(ServerPlayer player) {
        if (player.containerMenu instanceof QIOItemViewerContainer viewer) {
            QIOFrequency frequency = viewer.getFrequency();
            if (frequency != null && frequency.isValid() && !frequency.isRemoved()
                    && viewer.stillValid(player) && viewer.canPlayerAccess(player)) {
                return frequency;
            }
        }
        return null;
    }

    public static void sendState(ServerPlayer player, @Nullable QIOFrequency frequency) {
        FluidFrequencyStorage storage = frequency == null ? null : FluidQIO.getStorage(frequency);
        PacketDistributor.sendToPlayer(player, new FluidStatePayload(FluidNetworkSnapshot.of(storage)));
    }

    public static void handleRequest(RequestFluidStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                sendState(player, getOpenFrequency(player));
            }
        });
    }

    public static void handleDeposit(DepositFluidPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            QIOFrequency frequency = getOpenFrequency(player);
            if (frequency == null) {
                return;
            }
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            AbstractContainerMenu menu = player.containerMenu;
            ItemStack carried = menu.getCarried();
            if (storage == null || !storage.hasDrives()) {
                player.displayClientMessage(Component.translatable("message.qio_fluid_drive.no_fluid_drives")
                        .withStyle(ChatFormatting.RED), true);
                sendState(player, frequency);
                return;
            }
            if (carried.isEmpty()) {
                return;
            }
            FluidStack contained = FluidUtil.getFluidContained(carried).orElse(FluidStack.EMPTY);
            if (contained.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.qio_fluid_drive.no_fluid")
                        .withStyle(ChatFormatting.YELLOW), true);
                sendState(player, frequency);
                return;
            }
            long before = storage.getTotalAmount();
            FluidNetworkHandler target = new FluidNetworkHandler(storage);
            FluidActionResult result = FluidUtil.tryEmptyContainer(carried, target, Integer.MAX_VALUE, player, true);
            long inserted = storage.getTotalAmount() - before;
            if (!result.isSuccess() || inserted <= 0) {
                player.displayClientMessage(Component.translatable("message.qio_fluid_drive.no_room")
                        .withStyle(ChatFormatting.RED), true);
                sendState(player, frequency);
                return;
            }
            ItemStack emptiedContainer = result.getResult();
            if (carried.getCount() == 1) {
                menu.setCarried(emptiedContainer);
            } else {
                carried.shrink(1);
                menu.setCarried(carried);
                if (!emptiedContainer.isEmpty() && !player.getInventory().add(emptiedContainer)) {
                    player.drop(emptiedContainer, false);
                }
            }
            menu.broadcastChanges();
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.deposited",
                    contained.getHoverName(), Component.literal(String.format("%,d", inserted)).withStyle(ChatFormatting.AQUA)),
                    true);
            sendState(player, frequency);
        });
    }

    public static void handleTakeFluid(TakeFluidPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            QIOFrequency frequency = getOpenFrequency(player);
            if (frequency == null) {
                return;
            }
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            FluidStack requested = payload.fluid();
            if (storage == null || requested.isEmpty()) {
                return;
            }
            FluidStack identity = new FluidStack(requested.getFluidHolder(), 1, requested.getComponentsPatch());
            long stored = storage.getStored(identity);
            if (stored <= 0) {
                sendState(player, frequency);
                return;
            }
            AbstractContainerMenu menu = player.containerMenu;
            ItemStack carried = menu.getCarried();
            if (!carried.isEmpty()) {
                fillCarriedContainer(player, menu, carried, frequency, storage, identity, stored);
                return;
            }
            withdrawFilledBucket(player, menu, frequency, storage, identity, stored);
        });
    }

    private static void fillCarriedContainer(ServerPlayer player, AbstractContainerMenu menu, ItemStack carried,
            QIOFrequency frequency, FluidFrequencyStorage storage, FluidStack identity, long storedBefore) {
        FluidKey key = FluidKey.of(identity);
        SingleStoredFluidHandler source = new SingleStoredFluidHandler(storage, key);
        FluidActionResult result = FluidUtil.tryFillContainer(carried, source, Integer.MAX_VALUE, player, true);
        long extracted = storedBefore - storage.getStored(identity);
        if (!result.isSuccess() || extracted <= 0) {
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.cannot_fill_container")
                    .withStyle(ChatFormatting.YELLOW), true);
            sendState(player, frequency);
            return;
        }
        ItemStack filled = result.getResult();
        if (carried.getCount() == 1) {
            menu.setCarried(filled);
        } else {
            carried.shrink(1);
            menu.setCarried(carried);
            if (!filled.isEmpty() && !player.getInventory().add(filled)) {
                player.drop(filled, false);
            }
        }
        menu.broadcastChanges();
        player.displayClientMessage(Component.translatable("message.qio_fluid_drive.withdrew",
                Component.literal(String.format("%,d", extracted)).withStyle(ChatFormatting.AQUA),
                requestedName(identity)), true);
        sendState(player, frequency);
    }

    private static void withdrawFilledBucket(ServerPlayer player, AbstractContainerMenu menu, QIOFrequency frequency,
            FluidFrequencyStorage storage, FluidStack identity, long stored) {
        if (stored < FluidType.BUCKET_VOLUME) {
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.not_enough_fluid")
                    .withStyle(ChatFormatting.RED), true);
            sendState(player, frequency);
            return;
        }
        ItemStack emptyBucket = new ItemStack(Items.BUCKET);
        FluidStack oneBucket = new FluidStack(identity.getFluidHolder(), FluidType.BUCKET_VOLUME, identity.getComponentsPatch());
        ItemStack filledBucket = FluidUtil.getFilledBucket(oneBucket);
        if (filledBucket.isEmpty() || filledBucket.is(Items.BUCKET)) {
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.no_bucket_form")
                    .withStyle(ChatFormatting.RED), true);
            sendState(player, frequency);
            return;
        }
        if (frequency.massExtract(emptyBucket, 1, Action.SIMULATE) < 1) {
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.no_empty_bucket")
                    .withStyle(ChatFormatting.RED), true);
            sendState(player, frequency);
            return;
        }
        long extracted = storage.extract(identity, FluidType.BUCKET_VOLUME, Action.EXECUTE);
        if (extracted < FluidType.BUCKET_VOLUME) {
            if (extracted > 0) {
                storage.insert(identity, extracted, Action.EXECUTE);
            }
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.not_enough_fluid")
                    .withStyle(ChatFormatting.RED), true);
            sendState(player, frequency);
            return;
        }
        long removedBuckets = frequency.massExtract(emptyBucket, 1, Action.EXECUTE);
        if (removedBuckets < 1) {
            storage.insert(identity, FluidType.BUCKET_VOLUME, Action.EXECUTE);
            player.displayClientMessage(Component.translatable("message.qio_fluid_drive.no_empty_bucket")
                    .withStyle(ChatFormatting.RED), true);
            sendState(player, frequency);
            return;
        }
        ItemStack result = filledBucket.copyWithCount(1);
        menu.setCarried(result);
        menu.broadcastChanges();
        player.displayClientMessage(Component.translatable("message.qio_fluid_drive.withdrew_bucket",
                result.getHoverName()), true);
        sendState(player, frequency);
    }

    private static Component requestedName(FluidStack identity) {
        return new FluidStack(identity.getFluidHolder(), 1, identity.getComponentsPatch()).getHoverName();
    }
}
