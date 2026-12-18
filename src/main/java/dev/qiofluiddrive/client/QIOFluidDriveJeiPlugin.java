package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import java.util.List;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Lets players drag a fluid from JEI onto the copper drop slot in our fluid
 * filter panel. Kept in an isolated client-only class so JEI remains optional.
 */
@JeiPlugin
public final class QIOFluidDriveJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, "jei_fluid_filter");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(GuiQIOFilterHandler.class, new FluidFilterGhostHandler());
    }

    private static final class FluidFilterGhostHandler implements IGhostIngredientHandler<GuiQIOFilterHandler> {
        @Override
        public <I> List<Target<I>> getTargetsTyped(GuiQIOFilterHandler gui, ITypedIngredient<I> ingredient, boolean doStart) {
            Object raw = ingredient.getIngredient();
            if (raw instanceof ChemicalStack chemical && !chemical.isEmpty()) {
                GuiChemicalFilterWindow chemicalWindow = null;
                for (Object candidate : gui.getWindows()) {
                    if (candidate instanceof GuiChemicalFilterWindow window) {
                        chemicalWindow = window;
                        break;
                    }
                }
                if (chemicalWindow == null) {
                    return List.of();
                }
                final GuiChemicalFilterWindow targetWindow = chemicalWindow;
                Rect2i area = targetWindow.ghostSlotArea();
                return List.of(new Target<>() {
                    @Override
                    public Rect2i getArea() {
                        return area;
                    }

                    @Override
                    public void accept(I value) {
                        if (value instanceof ChemicalStack accepted && !accepted.isEmpty()) {
                            targetWindow.setDraft(accepted);
                        }
                    }
                });
            }
            if (!(raw instanceof FluidStack fluid) || fluid.isEmpty()) {
                return List.of();
            }
            GuiFluidFilterWindow window = null;
            for (Object candidate : gui.getWindows()) {
                if (candidate instanceof GuiFluidFilterWindow fluidWindow) {
                    window = fluidWindow;
                    break;
                }
            }
            if (window == null) {
                return List.of();
            }
            final GuiFluidFilterWindow fluidWindow = window;
            Rect2i area = window.ghostSlotArea();
            return List.of(new Target<>() {
                @Override
                public Rect2i getArea() {
                    return area;
                }

                @Override
                public void accept(I value) {
                    if (value instanceof FluidStack accepted && !accepted.isEmpty()) {
                        fluidWindow.setDraft(accepted);
                    }
                }
            });
        }

        @Override
        public void onComplete() {
        }
    }
}
