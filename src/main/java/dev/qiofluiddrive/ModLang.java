package dev.qiofluiddrive;

import mekanism.api.text.ILangEntry;

/** Language keys used through Mekanism's native two-tone tooltip and button formatting. */
public enum ModLang implements ILangEntry {
    FLUID_STORED_DETAIL("tooltip.qio_fluid_drive.fluid_detail"),
    FLUID_TYPES_DETAIL("tooltip.qio_fluid_drive.fluid_types"),
    FLUID_STORED_COUNT("tooltip.qio_fluid_drive.fluid_stored_count"),
    BUTTON_FLUID_FILTER("button.qio_fluid_drive.fluid_filter");

    private final String translationKey;

    ModLang(String translationKey) {
        this.translationKey = translationKey;
    }

    @Override
    public String getTranslationKey() {
        return translationKey;
    }
}
