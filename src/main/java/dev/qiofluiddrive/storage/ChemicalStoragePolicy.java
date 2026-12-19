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
        return chemical != null && ChemicalAttributeValidator.DEFAULT.process(chemical);
    }
}
