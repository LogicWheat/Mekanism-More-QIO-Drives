package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.ModLang;
import dev.qiofluiddrive.client.GuiFluidFilterWindow;
import dev.qiofluiddrive.client.GuiChemicalFilterWindow;
import java.util.ArrayList;
import java.util.List;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.button.TranslationButton;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.gui.qio.GuiQIOFilerSelect;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Inserts "Fluid" between Mekanism's native "Item" and "Tag" choices in the QIO
 * "Create New Filter" dialog. Native buttons are shifted down rather than
 * rebuilt, so their original callbacks and styling remain untouched.
 */
@Mixin(value = GuiQIOFilerSelect.class, remap = false)
public abstract class GuiQIOFilerSelectMixin {
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = 3), remap = false)
    private static int qioFluidDrive$enlargeDialog(int originalCount) {
        // The super(gui, tile, 3) call is unique in this constructor; reserve fluid and chemical rows.
        return originalCount + 2;
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$insertFluidChoice(IGuiWrapper gui, TileEntityQIOFilterHandler tile, CallbackInfo ci) {
        GuiWindow self = (GuiWindow) (Object) this;
        List<TranslationButton> choices = new ArrayList<>();
        for (GuiElement child : self.children()) {
            if (child instanceof TranslationButton button) {
                choices.add(button);
            }
        }
        if (choices.size() != 3) {
            // Upstream dialog layout changed; fail softly rather than corrupting the buttons.
            return;
        }
        // Native order: item, tag, mod-id. Make room for fluid and chemical before tag.
        choices.get(1).move(0, 40);
        choices.get(2).move(0, 40);
        GuiElement fluidButton = new TranslationButton(gui, self.getRelativeX() + 12, self.getRelativeY() + 39,
                128, 20, ModLang.BUTTON_FLUID_FILTER, (element, mouseX, mouseY) -> {
                    IGuiWrapper wrapper = element.gui();
                    wrapper.addWindow(new GuiFluidFilterWindow(wrapper, tile));
                    self.close();
                    return true;
                });
        ((GuiElementInvoker) (Object) self).qioFluidDrive$addChild(fluidButton);
        GuiElement chemicalButton = new TranslationButton(gui, self.getRelativeX() + 12, self.getRelativeY() + 59,
                128, 20, ModLang.BUTTON_CHEMICAL_FILTER, (element, mouseX, mouseY) -> {
                    IGuiWrapper wrapper = element.gui();
                    wrapper.addWindow(new GuiChemicalFilterWindow(wrapper, tile));
                    self.close();
                    return true;
                });
        ((GuiElementInvoker) (Object) self).qioFluidDrive$addChild(chemicalButton);
    }
}
