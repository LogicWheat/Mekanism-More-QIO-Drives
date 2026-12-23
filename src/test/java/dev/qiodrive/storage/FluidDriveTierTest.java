package dev.qiodrive.storage;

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

        // Optional Mekanism Extras tiers (1 item = 1 bucket). BLACK_HOLE/SINGULARITY saturate at Long.MAX_VALUE mB.
        long maxBuckets = Long.MAX_VALUE / 1_000L;
        long maxMb = maxBuckets * 1_000L;
        assertEquals(512_000_000_000L, FluidDriveTier.COLLAPSE.getDefaultCapacityBuckets());
        assertEquals(512_000_000_000_000L, FluidDriveTier.COLLAPSE.getDefaultCapacityMb());
        assertEquals(131_072, FluidDriveTier.COLLAPSE.getDefaultTypeCapacity());
        assertEquals(65_536_000_000_000L, FluidDriveTier.GAMMA.getDefaultCapacityBuckets());
        assertEquals(65_536_000_000_000_000L, FluidDriveTier.GAMMA.getDefaultCapacityMb());
        assertEquals(2_097_152, FluidDriveTier.GAMMA.getDefaultTypeCapacity());
        assertEquals(maxBuckets, FluidDriveTier.BLACK_HOLE.getDefaultCapacityBuckets());
        assertEquals(maxMb, FluidDriveTier.BLACK_HOLE.getDefaultCapacityMb());
        assertEquals(33_554_432, FluidDriveTier.BLACK_HOLE.getDefaultTypeCapacity());
        assertEquals(maxBuckets, FluidDriveTier.SINGULARITY.getDefaultCapacityBuckets());
        assertEquals(maxMb, FluidDriveTier.SINGULARITY.getDefaultCapacityMb());
        assertEquals(Integer.MAX_VALUE, FluidDriveTier.SINGULARITY.getDefaultTypeCapacity());
    }

    @Test
    void tiersUpgradeInStrictOrder() {
        assertEquals(FluidDriveTier.HYPER_DENSE, FluidDriveTier.BASE.getNext());
        assertEquals(FluidDriveTier.TIME_DILATING, FluidDriveTier.HYPER_DENSE.getNext());
        assertEquals(FluidDriveTier.SUPERMASSIVE, FluidDriveTier.TIME_DILATING.getNext());
        assertEquals(FluidDriveTier.COLLAPSE, FluidDriveTier.SUPERMASSIVE.getNext());
        assertEquals(FluidDriveTier.GAMMA, FluidDriveTier.COLLAPSE.getNext());
        assertEquals(FluidDriveTier.BLACK_HOLE, FluidDriveTier.GAMMA.getNext());
        assertEquals(FluidDriveTier.SINGULARITY, FluidDriveTier.BLACK_HOLE.getNext());
        assertEquals(null, FluidDriveTier.SINGULARITY.getNext());
    }

    @Test
    void registrationNamesAreLowercaseAndSeparated() {
        for (FluidDriveTier tier : FluidDriveTier.values()) {
            assertEquals(tier.getItemName().toLowerCase(java.util.Locale.ROOT), tier.getItemName());
            assertEquals(false, tier.getItemName().contains(" "));
        }
    }
}
