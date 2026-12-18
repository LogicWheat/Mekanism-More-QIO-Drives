package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.client.ClientPortFilters;
import dev.qiofluiddrive.client.FluidFilterRowElement;
import dev.qiofluiddrive.client.FluidFilterScrollSupport;
import dev.qiofluiddrive.client.ChemicalFilterRowElement;
import mekanism.client.gui.element.scroll.GuiScrollBar;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds native-styled fluid filter rows alongside Mekanism's three native rows
 * and includes fluid filters in the same scrollbar range.
 */
@Mixin(value = GuiQIOFilterHandler.class, remap = false)
public abstract class GuiQIOFilterHandlerMixin {
    @Shadow
    private GuiScrollBar scrollBar;

    @Inject(method = "addGuiElements", at = @At("TAIL"), remap = false)
    private void qioFluidDrive$addFluidFilterRows(CallbackInfo ci) {
        GuiQIOFilterHandler<?> self = (GuiQIOFilterHandler<?>) (Object) this;
        TileEntityQIOFilterHandler tile = self.getTileEntity();
        FluidFilterScrollSupport.register(scrollBar, () -> ClientPortFilters.get(tile.getBlockPos()).filters().size()
                + ClientPortFilters.getChemicals(tile.getBlockPos()).filters().size());
        // Pull the server-authoritative filter list whenever the port screen is opened.
        ClientPortFilters.request(tile.getBlockPos());
        GuiMekanismInvoker invoker = (GuiMekanismInvoker) (Object) self;
        for (int row = 0; row < 3; row++) {
            invoker.qioFluidDrive$addRenderableWidget(new FluidFilterRowElement(self, tile, scrollBar, row));
            invoker.qioFluidDrive$addRenderableWidget(new ChemicalFilterRowElement(self, tile, scrollBar, row));
        }
    }
}
