package dev.qiofluiddrive.storage;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Nullable;

/** Matches Mekanism's ordinary chemical tank/dropper validation policy (radioactive chemicals are rejected). */
public final class ChemicalStoragePolicy {
    private ChemicalStoragePolicy() {
    }

    public static boolean isAllowed(@Nullable Holder<Chemical> chemical) {
        return !isRadioactive(chemical) && chemical != null && ChemicalAttributeValidator.DEFAULT.process(chemical);
    }

    /** A radioactive material is one carrying Mekanism's radioactive chemical attribute (nuclear/spent nuclear waste etc.). */
    public static boolean isRadioactive(@Nullable Holder<Chemical> chemical) {
        return chemical != null && chemical.value().isRadioactive();
    }

    public static boolean isAllowedForDrive(@Nullable Holder<Chemical> chemical, boolean radioactiveOnly) {
        return radioactiveOnly ? isRadioactive(chemical) : isAllowed(chemical);
    }
}
