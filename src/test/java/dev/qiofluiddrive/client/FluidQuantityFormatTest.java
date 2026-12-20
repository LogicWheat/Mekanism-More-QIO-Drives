package dev.qiofluiddrive.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FluidQuantityFormatTest {

    @Test
    void smallQuantitiesUseAtMostOneDecimalPlace() {
        assertEquals("0mB", FluidQuantityFormat.format(0));
        assertEquals("750mB", FluidQuantityFormat.format(750));
        assertEquals("1.0B", FluidQuantityFormat.format(1_000));
        assertEquals("1.3B", FluidQuantityFormat.format(1_250));
        assertEquals("66.8B", FluidQuantityFormat.format(66_807));
        assertEquals("366.8B", FluidQuantityFormat.format(366_807));
        assertEquals("999.9B", FluidQuantityFormat.format(999_900));
    }

    @Test
    void largeQuantitiesUseMetricUnitsLikeOrdinaryQio() {
        assertEquals("1.0kB", FluidQuantityFormat.format(1_000_000));
        assertEquals("1.5kB", FluidQuantityFormat.format(1_500_000));
        assertEquals("999.9kB", FluidQuantityFormat.format(999_900_000));
        assertEquals("1.0MB", FluidQuantityFormat.format(1_000_000_000L));
        assertEquals("2.6MB", FluidQuantityFormat.format(2_628_160_000L));
        assertEquals("999.9MB", FluidQuantityFormat.format(999_996_213_130L));
        assertEquals("1.0GB", FluidQuantityFormat.format(1_000_000_000_000L));
        assertEquals("1.0TB", FluidQuantityFormat.format(1_000_000_000_000_000L));
        assertEquals("1.0PB", FluidQuantityFormat.format(1_000_000_000_000_000_000L));
    }

    @Test
    void exactTooltipAmountsAreAlwaysInMillibuckets() {
        assertEquals("1mB", FluidQuantityFormat.exactMillibuckets(1));
        assertEquals("366,807mB", FluidQuantityFormat.exactMillibuckets(366_807));
        assertEquals("1,000mB", FluidQuantityFormat.exactMillibuckets(1_000));
        assertEquals("999,996,213,130mB", FluidQuantityFormat.exactMillibuckets(999_996_213_130L));
    }
}
