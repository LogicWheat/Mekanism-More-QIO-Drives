package dev.qiofluiddrive.port;

import java.util.List;
import mekanism.api.chemical.ChemicalStack;

/** Duck interface added to Mekanism's QIO importer/exporter base block entity. */
public interface ChemicalFilterHolder {
    List<ChemicalFilter> qioDrives$getChemicalFilters();

    void qioDrives$setChemicalFilters(List<ChemicalFilter> filters);

    static boolean allows(ChemicalFilterHolder holder, ChemicalStack candidate, boolean withoutFilter) {
        boolean anyEnabled = false;
        for (ChemicalFilter filter : holder.qioDrives$getChemicalFilters()) {
            if (!filter.enabled() || filter.chemical().isEmpty()) {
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
