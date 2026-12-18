package dev.qiofluiddrive.qio;

import dev.qiofluiddrive.storage.StoredFluid;
import java.util.List;
import mekanism.api.Action;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Standard {@link IFluidHandler} view over the long-valued QIO fluid storage.
 * Int amounts at this boundary are clamped; the underlying store stays long.
 */
public final class FluidNetworkHandler implements IFluidHandler {
    private final FluidFrequencyStorage storage;

    public FluidNetworkHandler(FluidFrequencyStorage storage) {
        this.storage = storage;
    }

    @Override
    public int getTanks() {
        return Math.max(1, storage.snapshot().size());
    }

    @NotNull
    @Override
    public FluidStack getFluidInTank(int tank) {
        List<StoredFluid> snapshot = storage.snapshot();
        if (tank < 0 || tank >= snapshot.size()) {
            return FluidStack.EMPTY;
        }
        StoredFluid stored = snapshot.get(tank);
        return new FluidStack(stored.key().fluid(), (int) Math.min(Integer.MAX_VALUE, stored.amount()), stored.key().components());
    }

    @Override
    public int getTankCapacity(int tank) {
        return (int) Math.min(Integer.MAX_VALUE, storage.getTotalCapacity());
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return !stack.isEmpty();
    }

    @Override
    public int fill(@NotNull FluidStack resource, FluidAction action) {
        long inserted = storage.insert(resource, resource.getAmount(),
                action == FluidAction.EXECUTE ? Action.EXECUTE : Action.SIMULATE);
        return (int) Math.min(Integer.MAX_VALUE, inserted);
    }

    @NotNull
    @Override
    public FluidStack drain(@NotNull FluidStack resource, FluidAction action) {
        long removed = storage.extract(resource, resource.getAmount(),
                action == FluidAction.EXECUTE ? Action.EXECUTE : Action.SIMULATE);
        if (removed <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(resource.getFluidHolder(), (int) removed, resource.getComponentsPatch());
    }

    @NotNull
    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        StoredFluid extracted = storage.extractAny(maxDrain,
                action == FluidAction.EXECUTE ? Action.EXECUTE : Action.SIMULATE);
        if (extracted == null) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(extracted.key().fluid(), (int) extracted.amount(), extracted.key().components());
    }
}
