package dev.qiodrive.port;

/** Duck interface exposing the Speed-upgrade-scaled fluid throughput of a QIO port. */
public interface FluidPortSpeedAccess {
    int qioFluidDrive$getFluidBudgetMb();
}
