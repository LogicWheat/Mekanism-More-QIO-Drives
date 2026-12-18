package dev.qiofluiddrive.qio;

import mekanism.api.inventory.qio.IQIOComponent;
import mekanism.common.content.qio.QIOFrequency;
import org.jetbrains.annotations.Nullable;

/** Entry points for other modules to reach the fluid side of a QIO frequency. */
public final class FluidQIO {
    private FluidQIO() {
    }

    @Nullable
    public static FluidFrequencyStorage getStorage(@Nullable QIOFrequency frequency) {
        if (frequency instanceof FluidFrequencyAccess access) {
            return access.qioFluidDrive$getFluidStorage();
        }
        return null;
    }

    @Nullable
    public static FluidFrequencyStorage getStorage(@Nullable IQIOComponent component) {
        return component == null ? null : getStorage(component.getQIOFrequency() instanceof QIOFrequency qio ? qio : null);
    }
}
