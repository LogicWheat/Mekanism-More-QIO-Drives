package dev.qiofluiddrive.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ChemicalDriveTierTest {
    @Test
    void capacitiesMatchMekanismQioDriveTiersConvertedToBuckets() {
        assertEquals(16_000L, ChemicalDriveTier.BASE.getCapacityBuckets());
        assertEquals(16_000_000L, ChemicalDriveTier.BASE.getCapacityMb());
        assertEquals(128, ChemicalDriveTier.BASE.getTypeCapacity());
        assertEquals(128_000L, ChemicalDriveTier.HYPER_DENSE.getCapacityBuckets());
        assertEquals(128_000_000L, ChemicalDriveTier.HYPER_DENSE.getCapacityMb());
        assertEquals(256, ChemicalDriveTier.HYPER_DENSE.getTypeCapacity());
        assertEquals(1_048_000L, ChemicalDriveTier.TIME_DILATING.getCapacityBuckets());
        assertEquals(1_048_000_000L, ChemicalDriveTier.TIME_DILATING.getCapacityMb());
        assertEquals(1_024, ChemicalDriveTier.TIME_DILATING.getTypeCapacity());
        assertEquals(16_000_000_000L, ChemicalDriveTier.SUPERMASSIVE.getCapacityBuckets());
        assertEquals(16_000_000_000_000L, ChemicalDriveTier.SUPERMASSIVE.getCapacityMb());
        assertEquals(8_192, ChemicalDriveTier.SUPERMASSIVE.getTypeCapacity());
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
