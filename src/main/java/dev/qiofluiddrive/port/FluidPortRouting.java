package dev.qiofluiddrive.port;

import dev.qiofluiddrive.qio.FluidFrequencyStorage;
import dev.qiofluiddrive.qio.FluidQIO;
import dev.qiofluiddrive.storage.StoredFluid;
import mekanism.api.Action;
import mekanism.common.Mekanism;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.tile.qio.TileEntityQIOExporter;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import mekanism.common.tile.qio.TileEntityQIOImporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

/**
 * Server-side fluid half of QIO Importers and Exporters. Called from mixins at
 * the return of Mekanism's native item transfer, so it inherits Mekanism's
 * redstone gating, frequency validation and 10-tick cadence. Item and fluid
 * transfers are independent; a port can move fluids with no item inventory.
 */
public final class FluidPortRouting {
    /** Base fluid throughput per QIO port operation (every ten ticks), before Speed upgrades. */
    public static final long BASE_FLUID_BUDGET_MB = 4_000L;
    /** Mekanism's unupgraded item transit count; Speed upgrades add 32 per level to this value. */
    private static final int BASE_ITEM_TRANSIT_COUNT = 64;

    private FluidPortRouting() {
    }

    /**
     * Fluid throughput scales with Mekanism's Speed Upgrade exactly like its item transit
     * budget: 4,000 mB/operation at 0 upgrades, +2,000 mB per upgrade (max 20,000 at 8).
     */
    public static long fluidBudgetFor(int maxTransitCount) {
        return BASE_FLUID_BUDGET_MB * Math.max(BASE_ITEM_TRANSIT_COUNT, maxTransitCount) / BASE_ITEM_TRANSIT_COUNT;
    }

    @Nullable
    private static IFluidHandler targetFluidHandler(TileEntityQIOFilterHandler tile) {
        if (!(tile.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        Direction direction = tile.getDirection();
        BlockPos targetPos = tile.getBlockPos().relative(direction.getOpposite());
        return level.getCapability(Capabilities.FluidHandler.BLOCK, targetPos, direction);
    }

    @Nullable
    private static FluidFrequencyStorage activeStorage(TileEntityQIOFilterHandler tile, @Nullable QIOFrequency frequency) {
        if (frequency == null || !frequency.isValid() || frequency.isRemoved()) {
            return null;
        }
        FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
        return storage != null && storage.hasDrives() ? storage : null;
    }

    public static void importFluids(TileEntityQIOImporter importer, @Nullable QIOFrequency frequency) {
        FluidFrequencyStorage storage = activeStorage(importer, frequency);
        if (storage == null) {
            return;
        }
        IFluidHandler handler = targetFluidHandler(importer);
        if (handler == null) {
            return;
        }
        FluidFilterHolder holder = (FluidFilterHolder) importer;
        boolean fallback = importer.getImportWithoutFilter();
        long budget = ((FluidPortSpeedAccess) importer).qioFluidDrive$getFluidBudgetMb();
        int tanks = handler.getTanks();
        for (int i = 0; i < tanks && budget > 0; i++) {
            FluidStack inTank = handler.getFluidInTank(i);
            if (inTank.isEmpty() || !FluidFilterHolder.allows(holder, inTank, fallback)) {
                continue;
            }
            int requestAmount = (int) Math.min(Math.min(budget, (long) inTank.getAmount()), Integer.MAX_VALUE);
            if (requestAmount <= 0) {
                continue;
            }
            FluidStack request = new FluidStack(inTank.getFluidHolder(), requestAmount, inTank.getComponentsPatch());
            FluidStack simulatedDrain = handler.drain(request, FluidAction.SIMULATE);
            if (simulatedDrain.isEmpty()) {
                continue;
            }
            long accepted = storage.insert(simulatedDrain, simulatedDrain.getAmount(), Action.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack actualRequest = new FluidStack(simulatedDrain.getFluidHolder(), (int) accepted, simulatedDrain.getComponentsPatch());
            FluidStack drained = handler.drain(actualRequest, FluidAction.EXECUTE);
            if (drained.isEmpty()) {
                continue;
            }
            long inserted = storage.insert(drained, drained.getAmount(), Action.EXECUTE);
            if (inserted != drained.getAmount()) {
                // This should be impossible on the server thread. Try to return any unstored remainder
                // to the source tank rather than silently destroying it.
                long remainder = drained.getAmount() - inserted;
                if (remainder > 0) {
                    FluidStack remainderStack = new FluidStack(drained.getFluidHolder(), (int) remainder, drained.getComponentsPatch());
                    int returned = handler.fill(remainderStack, FluidAction.EXECUTE);
                    Mekanism.logger.error("QIO fluid importer at {} inserted {} of {} mB and could only return {} mB to its source.",
                            importer.getBlockPos(), inserted, drained.getAmount(), returned);
                    budget -= inserted + returned;
                    continue;
                }
            }
            budget -= inserted;
        }
    }

    public static void exportFluids(TileEntityQIOExporter exporter, @Nullable QIOFrequency frequency) {
        FluidFrequencyStorage storage = activeStorage(exporter, frequency);
        if (storage == null) {
            return;
        }
        IFluidHandler handler = targetFluidHandler(exporter);
        if (handler == null) {
            return;
        }
        FluidFilterHolder holder = (FluidFilterHolder) exporter;
        boolean fallback = exporter.getExportWithoutFilter();
        long budget = ((FluidPortSpeedAccess) exporter).qioFluidDrive$getFluidBudgetMb();
        for (StoredFluid entry : storage.snapshot()) {
            if (budget <= 0) {
                break;
            }
            FluidStack identity = new FluidStack(entry.key().fluid(), 1, entry.key().components());
            if (!FluidFilterHolder.allows(holder, identity, fallback)) {
                continue;
            }
            long available = storage.getStored(identity);
            if (available <= 0) {
                continue;
            }
            int offerAmount = (int) Math.min(Math.min(budget, available), Integer.MAX_VALUE);
            FluidStack offered = new FluidStack(entry.key().fluid(), offerAmount, entry.key().components());
            int simulatedFill = handler.fill(offered, FluidAction.SIMULATE);
            if (simulatedFill <= 0) {
                continue;
            }
            long toExtract = Math.min((long) simulatedFill, available);
            long extracted = storage.extract(offered, toExtract, Action.EXECUTE);
            if (extracted <= 0) {
                continue;
            }
            FluidStack toFill = new FluidStack(entry.key().fluid(), (int) extracted, entry.key().components());
            int filled = handler.fill(toFill, FluidAction.EXECUTE);
            if (filled < extracted) {
                long remainder = extracted - filled;
                FluidStack remainderStack = new FluidStack(entry.key().fluid(), (int) remainder, entry.key().components());
                long restored = storage.insert(remainderStack, remainder, Action.EXECUTE);
                if (restored != remainder) {
                    Mekanism.logger.error("QIO fluid exporter at {} could not return {} mB of a refused remainder to QIO (restored {} mB).",
                            exporter.getBlockPos(), remainder, restored);
                }
            }
            budget -= filled;
        }
    }
}
