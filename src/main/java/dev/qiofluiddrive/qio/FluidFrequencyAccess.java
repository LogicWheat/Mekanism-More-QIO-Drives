package dev.qiofluiddrive.qio;

/**
 * Duck interface implemented on Mekanism's {@code QIOFrequency} by our mixin.
 * A QIO frequency owns its fluid storage for as long as Mekanism keeps that
 * frequency alive; the actual data lives on the drive stacks in its arrays.
 */
public interface FluidFrequencyAccess {
    FluidFrequencyStorage qioFluidDrive$getFluidStorage();
}
