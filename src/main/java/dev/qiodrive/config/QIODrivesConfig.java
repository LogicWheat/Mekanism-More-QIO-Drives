package dev.qiodrive.config;

import dev.qiodrive.storage.ChemicalDriveTier;
import dev.qiodrive.storage.FluidDriveTier;
import java.util.Locale;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common configuration stored at {@code config/Mekanism/qio-drives.toml}.
 * Values are cached so early recipe conditions and plain unit tests always have the defaults available.
 */
public final class QIODrivesConfig {
    private QIODrivesConfig() {
    }

    public enum DriveFamily {
        FLUID, CHEMICAL, RADIOACTIVE;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static DriveFamily fromId(String id) {
            for (DriveFamily family : values()) {
                if (family.id().equalsIgnoreCase(id)) {
                    return family;
                }
            }
            return null;
        }
    }

    private static final String[] TIER_KEYS = {
            "base", "hyperDense", "timeDilating", "supermassive",
            "collapse", "gamma", "blackHole", "singularity"
    };

    private static final ModConfigSpec.BooleanValue ENABLE_FLUID_DRIVES;
    private static final ModConfigSpec.BooleanValue ENABLE_CHEMICAL_DRIVES;
    private static final ModConfigSpec.BooleanValue ENABLE_RADIOACTIVE_DRIVES;
    private static final ModConfigSpec.BooleanValue ENABLE_EXTRAS_DRIVES;
    private static final ModConfigSpec.LongValue[] FLUID_CAPACITY_MB = new ModConfigSpec.LongValue[TIER_KEYS.length];
    private static final ModConfigSpec.IntValue[] FLUID_TYPE_LIMIT = new ModConfigSpec.IntValue[TIER_KEYS.length];
    private static final ModConfigSpec.LongValue[] CHEMICAL_CAPACITY_MB = new ModConfigSpec.LongValue[TIER_KEYS.length];
    private static final ModConfigSpec.IntValue[] CHEMICAL_TYPE_LIMIT = new ModConfigSpec.IntValue[TIER_KEYS.length];
    private static final ModConfigSpec.LongValue[] RADIOACTIVE_CAPACITY_MB = new ModConfigSpec.LongValue[TIER_KEYS.length];
    private static final ModConfigSpec.IntValue[] RADIOACTIVE_TYPE_LIMIT = new ModConfigSpec.IntValue[TIER_KEYS.length];

    public static final ModConfigSpec SPEC;

    private static volatile boolean fluidDrivesEnabled = true;
    private static volatile boolean chemicalDrivesEnabled = true;
    private static volatile boolean radioactiveDrivesEnabled = true;
    private static volatile boolean extrasDrivesEnabled = true;
    private static volatile long[] fluidCapacityMb = defaultFluidCapacitiesMb();
    private static volatile int[] fluidTypeLimit = defaultFluidTypeLimits();
    private static volatile long[] chemicalCapacityMb = defaultChemicalCapacitiesMb();
    private static volatile int[] chemicalTypeLimit = defaultChemicalTypeLimits();
    private static volatile long[] radioactiveCapacityMb = defaultRadioactiveCapacitiesMb();
    private static volatile int[] radioactiveTypeLimit = defaultRadioactiveTypeLimits();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Mekanism: More QIO Drives common configuration. Edit while the game is closed; changes apply on next launch.")
                .push("drives");
        ENABLE_FLUID_DRIVES = builder
                .comment("Enable Fluid Drives. When false, Fluid Drives cannot be crafted and are hidden from the creative tab and recipe viewers. Existing drives remain registered and keep their contents.")
                .define("enableFluidDrives", true);
        ENABLE_CHEMICAL_DRIVES = builder
                .comment("Enable Chemical Drives. When false, Chemical Drives cannot be crafted and are hidden from the creative tab and recipe viewers. Existing drives remain registered and keep their contents.")
                .define("enableChemicalDrives", true);
        ENABLE_RADIOACTIVE_DRIVES = builder
                .comment("Enable QIO Radioactive Drives. When false, Radioactive Drives cannot be crafted and are hidden from the creative tab and recipe viewers. Existing drives remain registered and keep their contents.")
                .define("enableRadioactiveDrives", true);
        ENABLE_EXTRAS_DRIVES = builder
                .comment("Enable Mekanism Extras tier drives (Collapse, Gamma, Black Hole and Singularity) for all three drive families. When false, these Extras-tier drives cannot be crafted and are hidden from the creative tab and recipe viewers. Existing drives remain registered and keep their contents.")
                .define("enableExtrasDrives", true);
        builder.pop();

        builder.comment("Fluid Drive storage limits. Capacities are in millibuckets (mB); type limits are counts of distinct fluids/components.")
                .push("fluid_drives");
        FluidDriveTier[] fluidTiers = FluidDriveTier.values();
        for (int i = 0; i < fluidTiers.length; i++) {
            FluidDriveTier tier = fluidTiers[i];
            String key = TIER_KEYS[i];
            FLUID_CAPACITY_MB[i] = builder.comment(capacityComment(tier.name()))
                    .defineInRange(key + "CapacityMb", tier.getDefaultCapacityMb(), 1L, Long.MAX_VALUE);
            FLUID_TYPE_LIMIT[i] = builder.comment("Maximum number of distinct fluid types for " + tier.name() + " Fluid Drives.")
                    .defineInRange(key + "TypeLimit", tier.getDefaultTypeCapacity(), 1, Integer.MAX_VALUE);
        }
        builder.pop();

        builder.comment("Chemical Drive storage limits. Capacities are in millibuckets (mB); type limits are counts of distinct chemicals.")
                .push("chemical_drives");
        ChemicalDriveTier[] chemicalTiers = ChemicalDriveTier.values();
        for (int i = 0; i < chemicalTiers.length; i++) {
            ChemicalDriveTier tier = chemicalTiers[i];
            String key = TIER_KEYS[i];
            CHEMICAL_CAPACITY_MB[i] = builder.comment(capacityComment(tier.name()))
                    .defineInRange(key + "CapacityMb", tier.getDefaultCapacityMb(), 1L, Long.MAX_VALUE);
            CHEMICAL_TYPE_LIMIT[i] = builder.comment("Maximum number of distinct chemical types for " + tier.name() + " Chemical Drives.")
                    .defineInRange(key + "TypeLimit", tier.getDefaultTypeCapacity(), 1, Integer.MAX_VALUE);
        }
        builder.pop();

        builder.comment("QIO Radioactive Drive storage limits. These values are independent of Chemical Drives; defaults are 1/16 of the same-tier Chemical Drive.")
                .push("radioactive_drives");
        for (int i = 0; i < chemicalTiers.length; i++) {
            ChemicalDriveTier tier = chemicalTiers[i];
            String key = TIER_KEYS[i];
            RADIOACTIVE_CAPACITY_MB[i] = builder.comment(capacityComment(tier.name()))
                    .defineInRange(key + "CapacityMb", defaultRadioactiveCapacityMb(tier), 1L, Long.MAX_VALUE);
            RADIOACTIVE_TYPE_LIMIT[i] = builder.comment("Maximum number of distinct radioactive chemical types for " + tier.name() + " QIO Radioactive Drives.")
                    .defineInRange(key + "TypeLimit", defaultRadioactiveTypeLimit(tier), 1, Integer.MAX_VALUE);
        }
        builder.pop();
        SPEC = builder.build();
    }

    private static String capacityComment(String tier) {
        return "Storage capacity in mB for " + tier + " drives. Reducing a limit below existing contents never deletes stored material; it only prevents further insertions until the drive is below the new limit.";
    }

    private static long[] defaultFluidCapacitiesMb() {
        long[] values = new long[FluidDriveTier.values().length];
        for (FluidDriveTier tier : FluidDriveTier.values()) {
            values[tier.ordinal()] = tier.getDefaultCapacityMb();
        }
        return values;
    }

    private static int[] defaultFluidTypeLimits() {
        int[] values = new int[FluidDriveTier.values().length];
        for (FluidDriveTier tier : FluidDriveTier.values()) {
            values[tier.ordinal()] = tier.getDefaultTypeCapacity();
        }
        return values;
    }

    private static long[] defaultChemicalCapacitiesMb() {
        long[] values = new long[ChemicalDriveTier.values().length];
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            values[tier.ordinal()] = tier.getDefaultCapacityMb();
        }
        return values;
    }

    private static int[] defaultChemicalTypeLimits() {
        int[] values = new int[ChemicalDriveTier.values().length];
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            values[tier.ordinal()] = tier.getDefaultTypeCapacity();
        }
        return values;
    }

    private static long[] defaultRadioactiveCapacitiesMb() {
        long[] values = new long[ChemicalDriveTier.values().length];
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            values[tier.ordinal()] = defaultRadioactiveCapacityMb(tier);
        }
        return values;
    }

    private static int[] defaultRadioactiveTypeLimits() {
        int[] values = new int[ChemicalDriveTier.values().length];
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            values[tier.ordinal()] = defaultRadioactiveTypeLimit(tier);
        }
        return values;
    }

    public static void register(net.neoforged.fml.ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, SPEC, "Mekanism/qio-drives.toml");
    }

    public static void onLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) {
            reload();
        }
    }

    public static void onReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SPEC) {
            reload();
        }
    }

    private static void reload() {
        if (!SPEC.isLoaded()) {
            return;
        }
        fluidDrivesEnabled = ENABLE_FLUID_DRIVES.get();
        chemicalDrivesEnabled = ENABLE_CHEMICAL_DRIVES.get();
        radioactiveDrivesEnabled = ENABLE_RADIOACTIVE_DRIVES.get();
        extrasDrivesEnabled = ENABLE_EXTRAS_DRIVES.get();
        long[] fluidCapacity = new long[TIER_KEYS.length];
        int[] fluidTypes = new int[TIER_KEYS.length];
        long[] chemicalCapacity = new long[TIER_KEYS.length];
        int[] chemicalTypes = new int[TIER_KEYS.length];
        long[] radioactiveCapacity = new long[TIER_KEYS.length];
        int[] radioactiveTypes = new int[TIER_KEYS.length];
        for (int i = 0; i < TIER_KEYS.length; i++) {
            fluidCapacity[i] = FLUID_CAPACITY_MB[i].get();
            fluidTypes[i] = FLUID_TYPE_LIMIT[i].get();
            chemicalCapacity[i] = CHEMICAL_CAPACITY_MB[i].get();
            chemicalTypes[i] = CHEMICAL_TYPE_LIMIT[i].get();
            radioactiveCapacity[i] = RADIOACTIVE_CAPACITY_MB[i].get();
            radioactiveTypes[i] = RADIOACTIVE_TYPE_LIMIT[i].get();
        }
        fluidCapacityMb = fluidCapacity;
        fluidTypeLimit = fluidTypes;
        chemicalCapacityMb = chemicalCapacity;
        chemicalTypeLimit = chemicalTypes;
        radioactiveCapacityMb = radioactiveCapacity;
        radioactiveTypeLimit = radioactiveTypes;
    }

    public static boolean isFamilyEnabled(DriveFamily family) {
        return switch (family) {
            case FLUID -> fluidDrivesEnabled;
            case CHEMICAL -> chemicalDrivesEnabled;
            case RADIOACTIVE -> radioactiveDrivesEnabled;
        };
    }

    public static boolean isFamilyEnabled(String familyId) {
        DriveFamily family = DriveFamily.fromId(familyId);
        return family != null && isFamilyEnabled(family);
    }

    public static boolean isFluidDrivesEnabled() {
        return fluidDrivesEnabled;
    }

    public static boolean isChemicalDrivesEnabled() {
        return chemicalDrivesEnabled;
    }

    public static boolean isRadioactiveDrivesEnabled() {
        return radioactiveDrivesEnabled;
    }

    public static boolean isExtrasDrivesEnabled() {
        return extrasDrivesEnabled;
    }

    public static long fluidCapacityMb(FluidDriveTier tier) {
        return fluidCapacityMb[tier.ordinal()];
    }

    public static int fluidTypeLimit(FluidDriveTier tier) {
        return fluidTypeLimit[tier.ordinal()];
    }

    public static long chemicalCapacityMb(ChemicalDriveTier tier) {
        return chemicalCapacityMb[tier.ordinal()];
    }

    public static int chemicalTypeLimit(ChemicalDriveTier tier) {
        return chemicalTypeLimit[tier.ordinal()];
    }

    public static long radioactiveCapacityMb(ChemicalDriveTier tier) {
        return radioactiveCapacityMb[tier.ordinal()];
    }

    public static int radioactiveTypeLimit(ChemicalDriveTier tier) {
        return radioactiveTypeLimit[tier.ordinal()];
    }

    private static long defaultRadioactiveCapacityMb(ChemicalDriveTier tier) {
        return tier.getDefaultCapacityMb() / 16L;
    }

    private static int defaultRadioactiveTypeLimit(ChemicalDriveTier tier) {
        return tier.getDefaultTypeCapacity() / 16;
    }

}
