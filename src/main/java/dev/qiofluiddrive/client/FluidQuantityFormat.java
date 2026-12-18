package dev.qiofluiddrive.client;

import java.math.BigDecimal;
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
        if (millibuckets % 1_000L == 0L) {
            if (wholeBuckets < 10_000L) {
                return wholeBuckets + "B";
            }
            return UnitDisplayUtils.getDisplay(wholeBuckets, 1).getString() + "B";
        }
        // Fractional bucket amounts such as 1,500 mB -> 1.5B.
        return BigDecimal.valueOf(millibuckets, 3).stripTrailingZeros().toPlainString() + "B";
    }
}
