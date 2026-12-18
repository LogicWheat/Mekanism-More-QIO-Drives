package dev.qiofluiddrive.port;

/** Duck interface exposing the Speed-upgrade-scaled fluid throughput of a QIO port. */
public interface FluidPortSpeedAccess {
    int qioFluidDrive$getFluidBudgetMb();
}
