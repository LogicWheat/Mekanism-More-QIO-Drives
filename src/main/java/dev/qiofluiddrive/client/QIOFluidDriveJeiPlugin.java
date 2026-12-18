package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.client.ClientPortFilterUi.Layout;
import java.util.List;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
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
            if (!(raw instanceof FluidStack fluid) || fluid.isEmpty()) {
                return List.of();
            }
            Layout layout = ClientPortFilterUi.layout(gui);
            Rect2i area = new Rect2i(layout.slotX(), layout.slotY(), 18, 18);
            return List.of(new Target<>() {
                @Override
                public Rect2i getArea() {
                    return area;
                }

                @Override
                public void accept(I value) {
                    if (value instanceof FluidStack accepted && !accepted.isEmpty()) {
                        ClientPortFilters.addFluid(gui.getTileEntity().getBlockPos(), accepted);
                    }
                }
            });
        }

        @Override
        public void onComplete() {
        }
    }
}
