package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.storage.FluidKey;
import mekanism.api.Action;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Restricts a drain operation to the exact fluid type the player clicked in the
 * QIO dashboard, while still allowing any NeoForge fluid container to be filled.
 */
public final class SingleStoredFluidHandler implements IFluidHandler {
    private final FluidFrequencyStorage storage;
    private final FluidKey key;

    public SingleStoredFluidHandler(FluidFrequencyStorage storage, FluidKey key) {
        this.storage = storage;
        this.key = key;
    }

    private FluidStack identity() {
        return new FluidStack(key.fluid(), 1, key.components());
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @NotNull
    @Override
    public FluidStack getFluidInTank(int tank) {
        long stored = storage.getStored(identity());
        if (tank != 0 || stored <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(key.fluid(), (int) Math.min(Integer.MAX_VALUE, stored), key.components());
    }

    @Override
    public int getTankCapacity(int tank) {
        return (int) Math.min(Integer.MAX_VALUE, storage.getTotalCapacity());
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return tank == 0 && key.matches(stack);
    }

    @Override
    public int fill(@NotNull FluidStack resource, FluidAction action) {
        return 0;
    }

    @NotNull
    @Override
    public FluidStack drain(@NotNull FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !key.matches(resource) || resource.getAmount() <= 0) {
            return FluidStack.EMPTY;
        }
        long removed = storage.extract(resource, resource.getAmount(),
                action == FluidAction.EXECUTE ? Action.EXECUTE : Action.SIMULATE);
        if (removed <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(key.fluid(), (int) removed, key.components());
    }

    @NotNull
    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        long stored = storage.getStored(identity());
        long amount = Math.min(maxDrain, stored);
        if (amount <= 0) {
            return FluidStack.EMPTY;
        }
        long removed = storage.extract(identity(), amount,
                action == FluidAction.EXECUTE ? Action.EXECUTE : Action.SIMULATE);
        if (removed <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(key.fluid(), (int) removed, key.components());
    }
}
