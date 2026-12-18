package dev.qiofluiddrive.client;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.IntSupplier;
import mekanism.client.gui.element.scroll.GuiScrollBar;

/** Associates a QIO port scrollbar with the dynamic number of fluid filters. */
public final class FluidFilterScrollSupport {
    private static final Map<GuiScrollBar, IntSupplier> EXTRA_COUNTS =
            Collections.synchronizedMap(new IdentityHashMap<>());

    private FluidFilterScrollSupport() {
    }

    public static void register(GuiScrollBar scrollBar, IntSupplier extraCount) {
        EXTRA_COUNTS.put(scrollBar, extraCount);
    }

    public static int extraFor(GuiScrollBar scrollBar) {
        IntSupplier supplier = EXTRA_COUNTS.get(scrollBar);
        return supplier == null ? 0 : Math.max(0, supplier.getAsInt());
    }
}
