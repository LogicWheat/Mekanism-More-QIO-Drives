package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.client.FluidFilterScrollSupport;
import mekanism.client.gui.element.scroll.GuiScrollBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Extends only registered QIO port scrollbars by the synced fluid filter count. */
@Mixin(value = GuiScrollBar.class, remap = false)
public abstract class GuiScrollBarMixin {
    @Inject(method = "getMaxElements", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioFluidDrive$includeFluidFilters(CallbackInfoReturnable<Integer> cir) {
        int extra = FluidFilterScrollSupport.extraFor((GuiScrollBar) (Object) this);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }
}
