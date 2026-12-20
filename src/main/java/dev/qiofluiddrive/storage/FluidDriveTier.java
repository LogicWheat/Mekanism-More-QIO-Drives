package dev.qiofluiddrive.storage;

/**
 * Tiers mirror Mekanism's {@code QIODriveTier} one-for-one. Every item in the
 * upstream drive becomes one bucket (1,000 mB) of fluid in the fluid drive.
 */
public enum FluidDriveTier {
    // Display colours mirror Mekanism BaseTier BASIC/ADVANCED/ELITE/ULTIMATE.
    BASE("qio_fluid_drive", 0x5FFFB8, 16_000L, 128),
    HYPER_DENSE("qio_fluid_drive_hyper_dense", 0xFF806A, 128_000L, 256),
    TIME_DILATING("qio_fluid_drive_time_dilating", 0x4BF8FF, 1_048_000L, 1_024),
    SUPERMASSIVE("qio_fluid_drive_supermassive", 0xF787FF, 16_000_000_000L, 8_192);

    public static final long MB_PER_BUCKET = 1_000L;

    private final String itemName;
    private final int colorRgb;
    private final long capacityBuckets;
    private final int typeCapacity;
    private final long capacityMb;

    FluidDriveTier(String itemName, int colorRgb, long capacityBuckets, int typeCapacity) {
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

    /** Number of QIO Drive items this tier corresponds to. */
    public long getCapacityBuckets() {
        return capacityBuckets;
    }

    /** Fluid capacity, in millibuckets. */
    public long getCapacityMb() {
        return capacityMb;
    }

    public int getTypeCapacity() {
        return typeCapacity;
    }

    public FluidDriveTier getNext() {
        return switch (this) {
            case BASE -> HYPER_DENSE;
            case HYPER_DENSE -> TIME_DILATING;
            case TIME_DILATING -> SUPERMASSIVE;
            case SUPERMASSIVE -> null;
        };
    }
}
