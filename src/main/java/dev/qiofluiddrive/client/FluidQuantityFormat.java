package dev.qiofluiddrive.client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import mekanism.common.util.UnitDisplayUtils;

/** Compact QIO grid count label: buckets use B (>= 1 bucket), otherwise millibuckets use mB. */
public final class FluidQuantityFormat {
    private FluidQuantityFormat() {
    }

    public static String format(long millibuckets) {
        if (millibuckets < 1_000L) {
            return millibuckets + "mB";
        }
        long wholeBuckets = millibuckets / 1_000L;
        if (isCompact(millibuckets)) {
            if (millibuckets % 1_000L == 0L) {
                return UnitDisplayUtils.getDisplay(wholeBuckets, 1).getString() + "B";
            }
            // Preserve fractional buckets in the abbreviated form (one decimal is plenty at 10K+ B).
            double compactBuckets = BigDecimal.valueOf(millibuckets, 3).setScale(1, RoundingMode.HALF_UP).doubleValue();
            return String.format(Locale.ROOT, "%.1fkB", compactBuckets / 1_000.0).replace(".0kB", "kB");
        }
        if (millibuckets % 1_000L == 0L) {
            return wholeBuckets + "B";
        }
        // Fractional bucket amounts such as 1,500 mB -> 1.5B.
        return BigDecimal.valueOf(millibuckets, 3).stripTrailingZeros().toPlainString() + "B";
    }

    /** True when the grid count label abbreviates instead of showing the exact value (10,000+ B). */
    public static boolean isCompact(long millibuckets) {
        return millibuckets >= 10_000_000L;
    }

    /**
     * Exact stored amount in buckets for the extra fluid tooltip line. Whole buckets keep
     * grouping commas; fractional buckets keep up to three decimals (mB precision).
     */
    public static String exactBuckets(long millibuckets) {
        BigDecimal buckets = BigDecimal.valueOf(millibuckets, 3).stripTrailingZeros();
        if (buckets.scale() < 0) {
            buckets = buckets.setScale(0);
        }
        DecimalFormat format = new DecimalFormat("#,##0.###", DecimalFormatSymbols.getInstance(Locale.ROOT));
        format.setRoundingMode(RoundingMode.UNNECESSARY);
        return format.format(buckets) + "B";
    }
}
