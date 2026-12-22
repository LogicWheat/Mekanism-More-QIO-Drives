package dev.qiofluiddrive.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FluidDriveTierTest {

    @Test
    void capacitiesMatchMekanismQioDriveTiersConvertedToBuckets() {
        // Mekanism 10.7.19.85 QIODriveTier: count, types
        // BASE 16_000 / 128; HYPER_DENSE 128_000 / 256;
        // TIME_DILATING 1_048_000 / 1_024; SUPERMASSIVE 16_000_000_000 / 8_192.
        assertEquals(16_000L, FluidDriveTier.BASE.getDefaultCapacityBuckets());
        assertEquals(16_000_000L, FluidDriveTier.BASE.getDefaultCapacityMb());
        assertEquals(128, FluidDriveTier.BASE.getDefaultTypeCapacity());

        assertEquals(128_000L, FluidDriveTier.HYPER_DENSE.getDefaultCapacityBuckets());
        assertEquals(128_000_000L, FluidDriveTier.HYPER_DENSE.getDefaultCapacityMb());
        assertEquals(256, FluidDriveTier.HYPER_DENSE.getDefaultTypeCapacity());

        assertEquals(1_048_000L, FluidDriveTier.TIME_DILATING.getDefaultCapacityBuckets());
        assertEquals(1_048_000_000L, FluidDriveTier.TIME_DILATING.getDefaultCapacityMb());
        assertEquals(1_024, FluidDriveTier.TIME_DILATING.getDefaultTypeCapacity());

        assertEquals(16_000_000_000L, FluidDriveTier.SUPERMASSIVE.getDefaultCapacityBuckets());
        assertEquals(16_000_000_000_000L, FluidDriveTier.SUPERMASSIVE.getDefaultCapacityMb());
        assertEquals(8_192, FluidDriveTier.SUPERMASSIVE.getDefaultTypeCapacity());
    }

    @Test
    void tiersUpgradeInStrictOrder() {
        assertEquals(FluidDriveTier.HYPER_DENSE, FluidDriveTier.BASE.getNext());
        assertEquals(FluidDriveTier.TIME_DILATING, FluidDriveTier.HYPER_DENSE.getNext());
        assertEquals(FluidDriveTier.SUPERMASSIVE, FluidDriveTier.TIME_DILATING.getNext());
        assertEquals(null, FluidDriveTier.SUPERMASSIVE.getNext());
    }

    @Test
    void registrationNamesAreLowercaseAndSeparated() {
        for (FluidDriveTier tier : FluidDriveTier.values()) {
            assertEquals(tier.getItemName().toLowerCase(java.util.Locale.ROOT), tier.getItemName());
            assertEquals(false, tier.getItemName().contains(" "));
        }
    }
}
