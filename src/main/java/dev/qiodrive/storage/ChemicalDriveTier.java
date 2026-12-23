package dev.qiodrive.storage;

import dev.qiodrive.config.QIODrivesConfig;

/**
 * Tiers mirror Mekanism's QIODriveTier plus the optional Mekanism Extras tiers;
 * one item becomes one bucket (1,000 mB) of chemical.
 */
public enum ChemicalDriveTier {
    BASE("qio_chemical_drive", 0x5FFFB8, 16_000L, 128),
    HYPER_DENSE("qio_chemical_drive_hyper_dense", 0xFF806A, 128_000L, 256),
    TIME_DILATING("qio_chemical_drive_time_dilating", 0x4BF8FF, 1_048_000L, 1_024),
    SUPERMASSIVE("qio_chemical_drive_supermassive", 0xF787FF, 16_000_000_000L, 8_192),

    // Optional Mekanism Extras tiers. See FluidDriveTier for the saturation note:
    // COSMIC's Extras bucket count cannot fit in long mB, so COSMIC and INFINITE
    // both use the maximum representable long-mB capacity.
    ABSOLUTE("qio_chemical_drive_absolute", 0xEDEE46, 512_000_000_000L, 131_072),
    SUPREME("qio_chemical_drive_supreme", 0xA60002, 65_536_000_000_000L, 2_097_152),
    COSMIC("qio_chemical_drive_cosmic", 0xE7D4FF, 9_223_372_036_854_775L, 33_554_432),
    INFINITE("qio_chemical_drive_infinite", 0x00D93A, 9_223_372_036_854_775L, Integer.MAX_VALUE);

    public static final long MB_PER_BUCKET = 1_000L;

    private final String itemName;
    private final int colorRgb;
    private final long capacityBuckets;
    private final int typeCapacity;
    private final long capacityMb;

    ChemicalDriveTier(String itemName, int colorRgb, long capacityBuckets, int typeCapacity) {
        this.itemName = itemName;
        this.colorRgb = colorRgb;
        this.capacityBuckets = capacityBuckets;
        this.typeCapacity = typeCapacity;
        this.capacityMb = Math.multiplyExact(capacityBuckets, MB_PER_BUCKET);
    }

    public String getItemName() {
        return itemName;
    }

    public int getColorRgb() {
        return colorRgb;
    }

    public long getCapacityBuckets() {
        return capacityBuckets;
    }

    /** Chemical capacity, in millibuckets, as configured in {@code config/Mekanism/qio-drives.toml}. */
    public long getCapacityMb() {
        return QIODrivesConfig.chemicalCapacityMb(this);
    }

    public int getTypeCapacity() {
        return QIODrivesConfig.chemicalTypeLimit(this);
    }

    public long getDefaultCapacityMb() {
        return capacityMb;
    }

    public long getDefaultCapacityBuckets() {
        return capacityBuckets;
    }

    public int getDefaultTypeCapacity() {
        return typeCapacity;
    }

    public ChemicalDriveTier getNext() {
        return switch (this) {
            case BASE -> HYPER_DENSE;
            case HYPER_DENSE -> TIME_DILATING;
            case TIME_DILATING -> SUPERMASSIVE;
            case SUPERMASSIVE -> ABSOLUTE;
            case ABSOLUTE -> SUPREME;
            case SUPREME -> COSMIC;
            case COSMIC -> INFINITE;
            case INFINITE -> null;
        };
    }
}
