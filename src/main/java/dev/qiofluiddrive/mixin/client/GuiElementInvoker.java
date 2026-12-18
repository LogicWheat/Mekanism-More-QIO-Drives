package dev.qiofluiddrive.mixin.client;

import mekanism.client.gui.element.GuiElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes GuiElement's protected child registration to our QIO dialog mixin. */
@Mixin(value = GuiElement.class, remap = false)
public interface GuiElementInvoker {
    @Invoker("addChild")
    GuiElement qioFluidDrive$addChild(GuiElement element);
}
