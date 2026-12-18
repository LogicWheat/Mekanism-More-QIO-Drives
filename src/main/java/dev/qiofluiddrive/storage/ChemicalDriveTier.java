package dev.qiofluiddrive.storage;

/** Tiers mirror Mekanism's QIODriveTier; one item becomes one bucket (1,000 mB) of chemical. */
public enum ChemicalDriveTier {
    BASE("qio_chemical_drive", 0x5FFFB8, 16_000L, 128),
    HYPER_DENSE("hyper_dense_qio_chemical_drive", 0xFF806A, 128_000L, 256),
    TIME_DILATING("time_dilating_qio_chemical_drive", 0x4BF8FF, 1_048_000L, 1_024),
    SUPERMASSIVE("supermassive_qio_chemical_drive", 0xF787FF, 16_000_000_000L, 8_192);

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

    public long getCapacityMb() {
        return capacityMb;
    }

    public int getTypeCapacity() {
        return typeCapacity;
    }

    public ChemicalDriveTier getNext() {
        return switch (this) {
            case BASE -> HYPER_DENSE;
            case HYPER_DENSE -> TIME_DILATING;
            case TIME_DILATING -> SUPERMASSIVE;
            case SUPERMASSIVE -> null;
        };
    }
}
