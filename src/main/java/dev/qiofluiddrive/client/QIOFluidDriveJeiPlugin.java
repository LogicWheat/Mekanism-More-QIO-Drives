package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.network.SetRedstoneAdapterFilterPayload;
import dev.qiofluiddrive.registry.ModItems;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
import mekanism.client.gui.qio.GuiQIORedstoneAdapter;
import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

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
        registration.addGhostIngredientHandler(GuiQIORedstoneAdapter.class, new RedstoneAdapterGhostHandler());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        List<ItemStack> hidden = ModItems.disabledDriveStacks();
        if (!hidden.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hidden);
        }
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
                            ClientFilterSounds.playFilterSlotClick();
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
                            ClientFilterSounds.playFilterSlotClick();
                        }
                    }
            });
        }

        @Override
        public void onComplete() {
        }
    }

    /** Accepts JEI fluid and chemical ingredients on the QIO Redstone Adapter's filter slot. */
    private static final class RedstoneAdapterGhostHandler implements IGhostIngredientHandler<GuiQIORedstoneAdapter> {
        @Override
        public <I> List<Target<I>> getTargetsTyped(GuiQIORedstoneAdapter gui, ITypedIngredient<I> ingredient, boolean doStart) {
            Object raw = ingredient.getIngredient();
            boolean isFluid = raw instanceof FluidStack fluid && !fluid.isEmpty();
            boolean isChemical = raw instanceof ChemicalStack chemical && !chemical.isEmpty();
            if (!isFluid && !isChemical) {
                return List.of();
            }
            Rect2i area = new Rect2i(gui.getGuiLeft() + 7, gui.getGuiTop() + 30, 18, 18);
            return List.of(new Target<>() {
                @Override
                public Rect2i getArea() {
                    return area;
                }

                @Override
                public void accept(I value) {
                    if (value instanceof FluidStack fluid && !fluid.isEmpty()) {
                        PacketDistributor.sendToServer(SetRedstoneAdapterFilterPayload.fluid(gui.getTileEntity().getBlockPos(), fluid));
                        ClientFilterSounds.playRedstoneAdapterAccept();
                    } else if (value instanceof ChemicalStack chemical && !chemical.isEmpty()) {
                        PacketDistributor.sendToServer(SetRedstoneAdapterFilterPayload.chemical(gui.getTileEntity().getBlockPos(), chemical));
                        ClientFilterSounds.playRedstoneAdapterAccept();
                    }
                }
            });
        }

        @Override
        public void onComplete() {
        }
    }
}
