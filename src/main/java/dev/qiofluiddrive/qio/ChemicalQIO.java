package dev.qiofluiddrive.qio;

import mekanism.common.content.qio.QIOFrequency;
import org.jetbrains.annotations.Nullable;

public final class ChemicalQIO {
    private ChemicalQIO() {
    }

    @Nullable
    public static ChemicalFrequencyStorage getStorage(@Nullable QIOFrequency frequency) {
        if (frequency instanceof ChemicalFrequencyAccess access) {
            return access.qioDrives$getChemicalStorage();
        }
        return null;
    }
}
