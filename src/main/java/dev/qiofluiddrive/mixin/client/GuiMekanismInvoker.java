package dev.qiofluiddrive.mixin.client;

import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes Mekanism's protected renderable registration to the QIO filter screen mixin. */
@Mixin(value = GuiMekanism.class, remap = false)
public interface GuiMekanismInvoker {
    @Invoker("addRenderableWidget")
    GuiElement qioFluidDrive$addRenderableWidget(GuiElement element);
}
