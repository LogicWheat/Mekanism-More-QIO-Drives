package dev.qiofluiddrive.client;

import dev.emi.emi.api.EmiDragDropHandler;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.qiofluiddrive.network.SetRedstoneAdapterFilterPayload;
import dev.qiofluiddrive.registry.ModItems;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
import mekanism.client.gui.qio.GuiQIORedstoneAdapter;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.recipe_viewer.emi.ChemicalEmiStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * EMI recipe-viewer drag-and-drop bridge for the copper fluid ghost slot in
 * {@link GuiFluidFilterWindow}. Isolated client-only class so EMI stays optional.
 */
@EmiEntrypoint
public final class QIOFluidDriveEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        // EMI dispatches class keys by exact screen class, so use a generic handler.
        registry.addGenericDragDropHandler(new EmiFluidDropHandler());
        registry.removeEmiStacks(stack -> stack.getKey() instanceof Item item && ModItems.isDriveDisabled(item));
    }

    private static final class EmiFluidDropHandler implements EmiDragDropHandler<Screen> {
        private static final int DROP_HIGHLIGHT = 0x8822BB33;

        @Override
        public boolean dropStack(Screen screen, EmiIngredient ingredient, int x, int y) {
            if (screen instanceof GuiQIORedstoneAdapter adapter) {
                if (!contains(redstoneSlotArea(adapter), x, y)) {
                    return false;
                }
                ChemicalStack chemical = asChemicalStack(ingredient);
                if (chemical != null) {
                    PacketDistributor.sendToServer(SetRedstoneAdapterFilterPayload.chemical(adapter.getTileEntity().getBlockPos(), chemical));
                    ClientFilterSounds.playRedstoneAdapterAccept();
                    return true;
                }
                FluidStack fluid = asFluidStack(ingredient);
                if (fluid != null) {
                    PacketDistributor.sendToServer(SetRedstoneAdapterFilterPayload.fluid(adapter.getTileEntity().getBlockPos(), fluid));
                    ClientFilterSounds.playRedstoneAdapterAccept();
                    return true;
                }
                return false;
            }
            if (!(screen instanceof GuiQIOFilterHandler<?> gui)) {
                return false;
            }
            ChemicalStack chemical = asChemicalStack(ingredient);
            if (chemical != null) {
                GuiChemicalFilterWindow window = targetChemicalWindow(gui);
                if (window == null || !contains(window.ghostSlotArea(), x, y)) {
                    return false;
                }
                window.setDraft(chemical);
                ClientFilterSounds.playFilterSlotClick();
                return true;
            }
            GuiFluidFilterWindow window = targetWindow(gui);
            if (window == null || !contains(window.ghostSlotArea(), x, y)) {
                return false;
            }
            FluidStack fluid = asFluidStack(ingredient);
            if (fluid == null) {
                return false;
            }
            window.setDraft(fluid);
            ClientFilterSounds.playFilterSlotClick();
            return true;
        }

        @Override
        public void render(Screen screen, EmiIngredient dragged, GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            if (screen instanceof GuiQIORedstoneAdapter adapter) {
                if (asFluidStack(dragged) != null || asChemicalStack(dragged) != null) {
                    Rect2i target = redstoneSlotArea(adapter);
                    graphics.fill(target.getX(), target.getY(), target.getX() + target.getWidth(),
                            target.getY() + target.getHeight(), DROP_HIGHLIGHT);
                }
                return;
            }
            if (!(screen instanceof GuiQIOFilterHandler<?> gui)) {
                return;
            }
            if (asChemicalStack(dragged) != null) {
                GuiChemicalFilterWindow window = targetChemicalWindow(gui);
                if (window != null) {
                    Rect2i target = window.ghostSlotArea();
                    graphics.fill(target.getX(), target.getY(), target.getX() + target.getWidth(),
                            target.getY() + target.getHeight(), DROP_HIGHLIGHT);
                }
                return;
            }
            if (asFluidStack(dragged) == null) {
                return;
            }
            GuiFluidFilterWindow window = targetWindow(gui);
            if (window != null) {
                Rect2i target = window.ghostSlotArea();
                graphics.fill(target.getX(), target.getY(), target.getX() + target.getWidth(),
                        target.getY() + target.getHeight(), DROP_HIGHLIGHT);
            }
        }

        private static GuiFluidFilterWindow targetWindow(GuiQIOFilterHandler<?> gui) {
            for (Object candidate : gui.getWindows()) {
                if (candidate instanceof GuiFluidFilterWindow window) {
                    return window;
                }
            }
            return null;
        }

        private static GuiChemicalFilterWindow targetChemicalWindow(GuiQIOFilterHandler<?> gui) {
            for (Object candidate : gui.getWindows()) {
                if (candidate instanceof GuiChemicalFilterWindow window) {
                    return window;
                }
            }
            return null;
        }

        private static boolean contains(Rect2i area, int x, int y) {
            return x >= area.getX() && x < area.getX() + area.getWidth()
                    && y >= area.getY() && y < area.getY() + area.getHeight();
        }

        private static Rect2i redstoneSlotArea(GuiQIORedstoneAdapter gui) {
            return new Rect2i(gui.getGuiLeft() + 7, gui.getGuiTop() + 30, 18, 18);
        }

        private static FluidStack asFluidStack(EmiIngredient ingredient) {
            for (EmiStack emiStack : ingredient.getEmiStacks()) {
                if (emiStack.isEmpty() || !(emiStack.getKey() instanceof Fluid fluid)) {
                    continue;
                }
                DataComponentPatch patch = emiStack.getComponentChanges();
                // Plain fluid EmiStacks may report amount 0; use one bucket as the filter identity.
                FluidStack result = new FluidStack(fluid.builtInRegistryHolder(), FluidType.BUCKET_VOLUME, patch);
                if (!result.isEmpty()) {
                    return result;
                }
            }
            return null;
        }

        private static ChemicalStack asChemicalStack(EmiIngredient ingredient) {
            for (EmiStack emiStack : ingredient.getEmiStacks()) {
                if (emiStack instanceof ChemicalEmiStack chemicalStack && !chemicalStack.isEmpty()) {
                    ChemicalStack stack = chemicalStack.getStack();
                    if (!stack.isEmpty()) {
                        return stack;
                    }
                }
            }
            return null;
        }
    }
}
