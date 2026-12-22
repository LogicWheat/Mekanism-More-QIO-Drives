package dev.qiofluiddrive.storage;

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
    }

    @Test
    void chemicalTiersUpgradeInStrictOrder() {
        assertEquals(ChemicalDriveTier.HYPER_DENSE, ChemicalDriveTier.BASE.getNext());
        assertEquals(ChemicalDriveTier.TIME_DILATING, ChemicalDriveTier.HYPER_DENSE.getNext());
        assertEquals(ChemicalDriveTier.SUPERMASSIVE, ChemicalDriveTier.TIME_DILATING.getNext());
        assertEquals(null, ChemicalDriveTier.SUPERMASSIVE.getNext());
    }

    @Test
    void chemicalRegistrationNamesAreLowercaseAndSeparated() {
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            assertEquals(tier.getItemName().toLowerCase(java.util.Locale.ROOT), tier.getItemName());
            assertEquals(false, tier.getItemName().contains(" "));
        }
    }
}
