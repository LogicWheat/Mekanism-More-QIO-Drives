package dev.qiofluiddrive.client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Dashboard quantity formatting: compact metric bucket units on the grid, exact millibuckets in tooltips. */
public final class FluidQuantityFormat {
    /** Metric prefixes in the same order and symbols as Mekanism's UnitDisplayUtils (used by ordinary QIO stacks). */
    private static final String[] METRIC_PREFIXES = {"k", "M", "G", "T", "P", "E", "Z", "Y"};

    private FluidQuantityFormat() {
    }

    /**
     * Grid count label. Sub-bucket amounts stay whole mB. Amounts below 1 kB (1,000 B) show one decimal in B.
     * From 1 kB upward use metric bucket units (kB, MB, GB, TB, PB...) with one decimal, truncating like vanilla QIO
     * so a value just below a unit boundary does not round up to a quantity the player does not own.
     */
    public static String format(long millibuckets) {
        if (millibuckets < 1_000L) {
            return millibuckets + "mB";
        }
        if (millibuckets < 1_000_000L) {
            return BigDecimal.valueOf(millibuckets, 3).setScale(1, RoundingMode.HALF_UP).toPlainString() + "B";
        }
        double scaledBuckets = millibuckets / 1_000.0;
        int prefixIndex = -1;
        while (scaledBuckets >= 1_000.0 && prefixIndex < METRIC_PREFIXES.length - 1) {
            scaledBuckets /= 1_000.0;
            prefixIndex++;
        }
        // Same truncation as Mekanism's UnitDisplayUtils.roundDecimals(value, 1), e.g. 999.999 -> 999.9M.
        long tenths = (long) (scaledBuckets * 10.0);
        return (tenths / 10L) + "." + Math.abs(tenths % 10L) + METRIC_PREFIXES[prefixIndex] + "B";
    }

    /** Always-visible tooltip line: exact stored amount in millibuckets with grouping separators. */
    public static String exactMillibuckets(long millibuckets) {
        DecimalFormat format = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.ROOT));
        format.setRoundingMode(RoundingMode.UNNECESSARY);
        return format.format(millibuckets) + "mB";
    }
}
