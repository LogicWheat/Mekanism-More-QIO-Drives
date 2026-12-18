package dev.qiofluiddrive.port;

import dev.qiofluiddrive.storage.FluidKey;
import java.util.List;
import net.neoforged.neoforge.fluids.FluidStack;

/** Duck interface added to Mekanism's QIO importer/exporter base block entity. */
public interface FluidFilterHolder {
    List<FluidFilter> qioFluidDrive$getFluidFilters();

    void qioFluidDrive$setFluidFilters(List<FluidFilter> filters);

    /**
     * Native QIO item filters are inclusion-only and fall back to the tile's
     * "without filter" switch when none are enabled. Fluid filters follow the
     * same rule independently of item filters.
     */
    static boolean allows(FluidFilterHolder holder, FluidStack candidate, boolean withoutFilter) {
        boolean anyEnabled = false;
        for (FluidFilter filter : holder.qioFluidDrive$getFluidFilters()) {
            if (!filter.enabled() || filter.fluid().isEmpty()) {
                continue;
            }
            anyEnabled = true;
            if (filter.matches(candidate)) {
                return true;
            }
        }
        return !anyEnabled && withoutFilter;
    }
}
