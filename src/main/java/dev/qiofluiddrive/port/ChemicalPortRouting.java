package dev.qiofluiddrive.port;

import dev.qiofluiddrive.qio.ChemicalFrequencyStorage;
import dev.qiofluiddrive.qio.ChemicalQIO;
import dev.qiofluiddrive.storage.StoredChemical;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.Mekanism;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.tile.qio.TileEntityQIOExporter;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import mekanism.common.tile.qio.TileEntityQIOImporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** Server-side chemical half of QIO Importers and Exporters, sharing the fluid speed budget. */
public final class ChemicalPortRouting {
    private ChemicalPortRouting() {
    }

    @Nullable
    private static IChemicalHandler targetChemicalHandler(TileEntityQIOFilterHandler tile) {
        if (!(tile.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        Direction direction = tile.getDirection();
        BlockPos targetPos = tile.getBlockPos().relative(direction.getOpposite());
        return level.getCapability(Capabilities.CHEMICAL.block(), targetPos, direction);
    }

    @Nullable
    private static ChemicalFrequencyStorage activeStorage(@Nullable QIOFrequency frequency) {
        if (frequency == null || !frequency.isValid() || frequency.isRemoved()) {
            return null;
        }
        ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
        return storage != null && storage.hasDrives() ? storage : null;
    }

    public static void importChemicals(TileEntityQIOImporter importer, @Nullable QIOFrequency frequency) {
        ChemicalFrequencyStorage storage = activeStorage(frequency);
        if (storage == null) {
            return;
        }
        IChemicalHandler handler = targetChemicalHandler(importer);
        if (handler == null) {
            return;
        }
        ChemicalFilterHolder holder = (ChemicalFilterHolder) importer;
        importChemicals(handler, storage, holder, importer.getImportWithoutFilter(),
                ((FluidPortSpeedAccess) importer).qioFluidDrive$getFluidBudgetMb());
    }

    /** Core import loop, separated so real tank/port handler behavior can be integration-tested. */
    public static void importChemicals(IChemicalHandler handler, ChemicalFrequencyStorage storage,
            ChemicalFilterHolder holder, boolean fallback, long budget) {
        int tanks = handler.getChemicalTanks();
        for (int i = 0; i < tanks && budget > 0; i++) {
            ChemicalStack inTank = handler.getChemicalInTank(i);
            if (inTank.isEmpty() || !ChemicalFilterHolder.allows(holder, inTank, fallback)) {
                continue;
            }
            long requestAmount = Math.min(budget, inTank.getAmount());
            if (requestAmount <= 0) {
                continue;
            }
            ChemicalStack simulatedDrain = handler.extractChemical(i, requestAmount, Action.SIMULATE);
            if (simulatedDrain.isEmpty()) {
                continue;
            }
            long accepted = storage.insert(simulatedDrain, simulatedDrain.getAmount(), Action.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            ChemicalStack drained = handler.extractChemical(i, accepted, Action.EXECUTE);
            if (drained.isEmpty()) {
                continue;
            }
            long inserted = storage.insert(drained, drained.getAmount(), Action.EXECUTE);
            if (inserted < drained.getAmount()) {
                long remainder = drained.getAmount() - inserted;
                ChemicalStack leftover = drained.copyWithAmount(remainder);
                ChemicalStack returned = handler.insertChemical(i, leftover, Action.EXECUTE);
                long returnedAmount = remainder - returned.getAmount();
                Mekanism.logger.error("QIO chemical importer inserted {} of {} mB and returned {} mB to its source.",
                        inserted, drained.getAmount(), returnedAmount);
                budget -= inserted + returnedAmount;
                continue;
            }
            budget -= inserted;
        }
    }

    public static void exportChemicals(TileEntityQIOExporter exporter, @Nullable QIOFrequency frequency) {
        ChemicalFrequencyStorage storage = activeStorage(frequency);
        if (storage == null) {
            return;
        }
        IChemicalHandler handler = targetChemicalHandler(exporter);
        if (handler == null) {
            return;
        }
        ChemicalFilterHolder holder = (ChemicalFilterHolder) exporter;
        exportChemicals(handler, storage, holder, exporter.getExportWithoutFilter(),
                ((FluidPortSpeedAccess) exporter).qioFluidDrive$getFluidBudgetMb());
    }

    /** Core export loop, separated for integration testing with a synthetic chemical handler. */
    public static void exportChemicals(IChemicalHandler handler, ChemicalFrequencyStorage storage,
            ChemicalFilterHolder holder, boolean fallback, long budget) {
        for (StoredChemical entry : storage.snapshot()) {
            if (budget <= 0) {
                break;
            }
            ChemicalStack identity = entry.identityStack();
            if (!ChemicalFilterHolder.allows(holder, identity, fallback)) {
                continue;
            }
            long available = storage.getStored(identity);
            if (available <= 0) {
                continue;
            }
            long offerAmount = Math.min(budget, available);
            ChemicalStack offered = identity.copyWithAmount(offerAmount);
            ChemicalStack simulatedRemainder = handler.insertChemical(offered, Action.SIMULATE);
            long accepted = offerAmount - simulatedRemainder.getAmount();
            if (accepted <= 0) {
                continue;
            }
            long extracted = storage.extract(identity, accepted, Action.EXECUTE);
            if (extracted <= 0) {
                continue;
            }
            ChemicalStack executedRemainder = handler.insertChemical(identity.copyWithAmount(extracted), Action.EXECUTE);
            long inserted = extracted - executedRemainder.getAmount();
            if (inserted < extracted) {
                long remainder = extracted - inserted;
                long restored = storage.insert(identity.copyWithAmount(remainder), remainder, Action.EXECUTE);
                if (restored != remainder) {
                    Mekanism.logger.error("QIO chemical exporter could not return {} mB of a refused remainder to QIO (restored {} mB).",
                            remainder, restored);
                }
            }
            budget -= inserted;
        }
    }
}
