package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.network.DepositFluidPayload;
import dev.qiofluiddrive.network.FluidStatePayload;
import dev.qiofluiddrive.network.RequestFluidStatePayload;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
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
}
