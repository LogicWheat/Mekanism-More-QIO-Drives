package dev.qiodrive.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ChemicalDriveTierTest {
    @Test
    void capacitiesMatchMekanismQioDriveTiersConvertedToBuckets() {
        assertEquals(16_000L, ChemicalDriveTier.BASE.getDefaultCapacityBuckets());
        assertEquals(16_000_000L, ChemicalDriveTier.BASE.getDefaultCapacityMb());
        assertEquals(128, ChemicalDriveTier.BASE.getDefaultTypeCapacity());
        assertEquals(128_000L, ChemicalDriveTier.HYPER_DENSE.getDefaultCapacityBuckets());
        assertEquals(128_000_000L, ChemicalDriveTier.HYPER_DENSE.getDefaultCapacityMb());
        assertEquals(256, ChemicalDriveTier.HYPER_DENSE.getDefaultTypeCapacity());
        assertEquals(1_048_000L, ChemicalDriveTier.TIME_DILATING.getDefaultCapacityBuckets());
        assertEquals(1_048_000_000L, ChemicalDriveTier.TIME_DILATING.getDefaultCapacityMb());
        assertEquals(1_024, ChemicalDriveTier.TIME_DILATING.getDefaultTypeCapacity());
        assertEquals(16_000_000_000L, ChemicalDriveTier.SUPERMASSIVE.getDefaultCapacityBuckets());
        assertEquals(16_000_000_000_000L, ChemicalDriveTier.SUPERMASSIVE.getDefaultCapacityMb());
        assertEquals(8_192, ChemicalDriveTier.SUPERMASSIVE.getDefaultTypeCapacity());
        long maxBuckets = Long.MAX_VALUE / 1_000L;
        long maxMb = maxBuckets * 1_000L;
        assertEquals(512_000_000_000L, ChemicalDriveTier.COLLAPSE.getDefaultCapacityBuckets());
        assertEquals(512_000_000_000_000L, ChemicalDriveTier.COLLAPSE.getDefaultCapacityMb());
        assertEquals(131_072, ChemicalDriveTier.COLLAPSE.getDefaultTypeCapacity());
        assertEquals(65_536_000_000_000L, ChemicalDriveTier.GAMMA.getDefaultCapacityBuckets());
        assertEquals(65_536_000_000_000_000L, ChemicalDriveTier.GAMMA.getDefaultCapacityMb());
        assertEquals(2_097_152, ChemicalDriveTier.GAMMA.getDefaultTypeCapacity());
        assertEquals(maxBuckets, ChemicalDriveTier.BLACK_HOLE.getDefaultCapacityBuckets());
        assertEquals(maxMb, ChemicalDriveTier.BLACK_HOLE.getDefaultCapacityMb());
        assertEquals(33_554_432, ChemicalDriveTier.BLACK_HOLE.getDefaultTypeCapacity());
        assertEquals(maxBuckets, ChemicalDriveTier.SINGULARITY.getDefaultCapacityBuckets());
        assertEquals(maxMb, ChemicalDriveTier.SINGULARITY.getDefaultCapacityMb());
        assertEquals(Integer.MAX_VALUE, ChemicalDriveTier.SINGULARITY.getDefaultTypeCapacity());
    }

    @Test
    void chemicalTiersUpgradeInStrictOrder() {
        assertEquals(ChemicalDriveTier.HYPER_DENSE, ChemicalDriveTier.BASE.getNext());
        assertEquals(ChemicalDriveTier.TIME_DILATING, ChemicalDriveTier.HYPER_DENSE.getNext());
        assertEquals(ChemicalDriveTier.SUPERMASSIVE, ChemicalDriveTier.TIME_DILATING.getNext());
        assertEquals(ChemicalDriveTier.COLLAPSE, ChemicalDriveTier.SUPERMASSIVE.getNext());
        assertEquals(ChemicalDriveTier.GAMMA, ChemicalDriveTier.COLLAPSE.getNext());
        assertEquals(ChemicalDriveTier.BLACK_HOLE, ChemicalDriveTier.GAMMA.getNext());
        assertEquals(ChemicalDriveTier.SINGULARITY, ChemicalDriveTier.BLACK_HOLE.getNext());
        assertEquals(null, ChemicalDriveTier.SINGULARITY.getNext());
    }

    @Test
    void chemicalRegistrationNamesAreLowercaseAndSeparated() {
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            assertEquals(tier.getItemName().toLowerCase(java.util.Locale.ROOT), tier.getItemName());
            assertEquals(false, tier.getItemName().contains(" "));
        }
    }
}
