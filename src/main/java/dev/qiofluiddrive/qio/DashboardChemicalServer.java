package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.network.ChemicalStatePayload;
import dev.qiofluiddrive.network.DepositChemicalPayload;
import dev.qiofluiddrive.network.RequestChemicalStatePayload;
import dev.qiofluiddrive.network.TakeChemicalPayload;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.content.qio.QIOFrequency;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/** Server-authoritative dashboard chemical actions for droppers and chemical tanks. */
public final class DashboardChemicalServer {
    private DashboardChemicalServer() {
    }

    @Nullable
    private static ChemicalFrequencyStorage openStorage(ServerPlayer player) {
        QIOFrequency frequency = DashboardFluidServer.getOpenFrequency(player);
        ChemicalFrequencyStorage storage = frequency == null ? null : ChemicalQIO.getStorage(frequency);
        return storage != null && storage.hasDrives() ? storage : null;
    }

    public static void sendState(ServerPlayer player, @Nullable QIOFrequency frequency) {
        ChemicalFrequencyStorage storage = frequency == null ? null : ChemicalQIO.getStorage(frequency);
        PacketDistributor.sendToPlayer(player, new ChemicalStatePayload(ChemicalFrequencySnapshot.of(storage)));
    }

    public static void handleRequest(RequestChemicalStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                sendState(player, DashboardFluidServer.getOpenFrequency(player));
            }
        });
    }

    public static void handleDeposit(DepositChemicalPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            QIOFrequency frequency = DashboardFluidServer.getOpenFrequency(player);
            if (frequency == null) {
                return;
            }
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            AbstractContainerMenu menu = player.containerMenu;
            ItemStack carried = menu.getCarried();
            if (carried.isEmpty()) {
                return;
            }
            if (storage == null || !storage.hasDrives()) {
                player.displayClientMessage(Component.translatable("message.qio_drives.no_chemical_drives")
                        .withStyle(ChatFormatting.RED), true);
                sendState(player, frequency);
                return;
            }
            ItemStack single = carried.copyWithCount(1);
            IChemicalHandler handler = Capabilities.CHEMICAL.getCapability(single);
            if (handler == null) {
                return;
            }
            long moved = 0;
            ChemicalStack movedType = ChemicalStack.EMPTY;
            for (int tank = 0; tank < handler.getChemicalTanks(); tank++) {
                ChemicalStack available = handler.getChemicalInTank(tank);
                if (available.isEmpty()) {
                    continue;
                }
                long accepted = storage.insert(available, available.getAmount(), Action.SIMULATE);
                if (accepted <= 0) {
                    continue;
                }
                ChemicalStack extracted = extractTank(handler, tank, accepted, Action.EXECUTE);
                if (extracted.isEmpty()) {
                    continue;
                }
                long inserted = storage.insert(extracted, extracted.getAmount(), Action.EXECUTE);
                if (inserted < extracted.getAmount()) {
                    insertTank(handler, tank, extracted.copyWithAmount(extracted.getAmount() - inserted), Action.EXECUTE);
                }
                if (inserted > 0) {
                    moved += inserted;
                    if (movedType.isEmpty()) {
                        movedType = extracted.copyWithAmount(1);
                    }
                }
            }
            if (moved <= 0) {
                player.displayClientMessage(Component.translatable("message.qio_drives.no_chemical_room")
                        .withStyle(ChatFormatting.RED), true);
                sendState(player, frequency);
                return;
            }
            replaceSingleUsedContainer(player, menu, carried, single);
            menu.broadcastChanges();
            player.displayClientMessage(Component.translatable("message.qio_drives.chemical_deposited",
                    movedType.getTextComponent(),
                    Component.literal(String.format("%,d", moved)).withStyle(ChatFormatting.AQUA)), true);
            sendState(player, frequency);
        });
    }

    public static void handleTake(TakeChemicalPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            QIOFrequency frequency = DashboardFluidServer.getOpenFrequency(player);
            if (frequency == null) {
                return;
            }
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            AbstractContainerMenu menu = player.containerMenu;
            ItemStack carried = menu.getCarried();
            // Deliberately do nothing with an empty cursor: chemicals are never drawn as filled buckets.
            if (storage == null || carried.isEmpty() || payload.chemical().isEmpty()) {
                return;
            }
            ChemicalStack identity = new ChemicalStack(payload.chemical().getChemicalHolder(), 1);
            long stored = storage.getStored(identity);
            if (stored <= 0) {
                sendState(player, frequency);
                return;
            }
            ItemStack single = carried.copyWithCount(1);
            IChemicalHandler handler = Capabilities.CHEMICAL.getCapability(single);
            if (handler == null) {
                return;
            }
            long moved = 0;
            long remainingAvailable = stored;
            for (int tank = 0; tank < handler.getChemicalTanks() && remainingAvailable > 0; tank++) {
                ChemicalStack existing = handler.getChemicalInTank(tank);
                if (!existing.isEmpty() && !ChemicalStack.isSameChemical(existing, identity)) {
                    continue;
                }
                long free = handler.getChemicalTankCapacity(tank) - existing.getAmount();
                if (free <= 0) {
                    continue;
                }
                long offer = Math.min(free, remainingAvailable);
                ChemicalStack simulatedRemainder = insertTank(handler, tank, identity.copyWithAmount(offer), Action.SIMULATE);
                long accepted = offer - simulatedRemainder.getAmount();
                if (accepted <= 0) {
                    continue;
                }
                ChemicalStack executedRemainder = insertTank(handler, tank, identity.copyWithAmount(accepted), Action.EXECUTE);
                long insertedIntoItem = accepted - executedRemainder.getAmount();
                if (insertedIntoItem <= 0) {
                    continue;
                }
                long extracted = storage.extract(identity, insertedIntoItem, Action.EXECUTE);
                if (extracted < insertedIntoItem) {
                    extractTank(handler, tank, insertedIntoItem - extracted, Action.EXECUTE);
                }
                moved += extracted;
                remainingAvailable -= extracted;
            }
            if (moved <= 0) {
                player.displayClientMessage(Component.translatable("message.qio_drives.cannot_fill_chemical_container")
                        .withStyle(ChatFormatting.YELLOW), true);
                sendState(player, frequency);
                return;
            }
            replaceSingleUsedContainer(player, menu, carried, single);
            menu.broadcastChanges();
            player.displayClientMessage(Component.translatable("message.qio_drives.chemical_withdrew",
                    Component.literal(String.format("%,d", moved)).withStyle(ChatFormatting.AQUA),
                    identity.getTextComponent()), true);
            sendState(player, frequency);
        });
    }

    private static void replaceSingleUsedContainer(ServerPlayer player, AbstractContainerMenu menu, ItemStack carried,
            ItemStack updatedSingle) {
        if (carried.getCount() == 1) {
            menu.setCarried(updatedSingle);
        } else {
            carried.shrink(1);
            menu.setCarried(carried);
            if (!updatedSingle.isEmpty() && !player.getInventory().add(updatedSingle)) {
                player.drop(updatedSingle, false);
            }
        }
    }

    /** Use Mekanism's live tank with MANUAL automation so droppers/tanks are not rate-limited to internal transfer rates. */
    private static ChemicalStack extractTank(IChemicalHandler handler, int tank, long amount, Action action) {
        if (handler instanceof IMekanismChemicalHandler mek) {
            IChemicalTank chemicalTank = mek.getChemicalTank(tank, null);
            if (chemicalTank != null) {
                return chemicalTank.extract(amount, action, AutomationType.MANUAL);
            }
        }
        return handler.extractChemical(tank, amount, action);
    }

    private static ChemicalStack insertTank(IChemicalHandler handler, int tank, ChemicalStack stack, Action action) {
        if (handler instanceof IMekanismChemicalHandler mek) {
            IChemicalTank chemicalTank = mek.getChemicalTank(tank, null);
            if (chemicalTank != null) {
                return chemicalTank.insert(stack, action, AutomationType.MANUAL);
            }
        }
        return handler.insertChemical(tank, stack, action);
    }
}
