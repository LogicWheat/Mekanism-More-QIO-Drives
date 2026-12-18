package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.client.ClientFluidState;
import dev.qiofluiddrive.client.ClientChemicalState;
import dev.qiofluiddrive.client.ClientChemicalRendering;
import dev.qiofluiddrive.client.ChemicalScrollableSlot;
import dev.qiofluiddrive.client.FluidScrollableSlot;
import dev.qiofluiddrive.network.TakeFluidPayload;
import dev.qiofluiddrive.network.TakeChemicalPayload;
import dev.qiofluiddrive.qio.ChemicalFrequencySnapshot;
import dev.qiofluiddrive.qio.FluidNetworkSnapshot;
import dev.qiofluiddrive.storage.StoredChemical;
import dev.qiofluiddrive.storage.StoredFluid;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.QIOItemViewerContainer.ListSortType;
import mekanism.common.inventory.container.QIOItemViewerContainer.SortDirection;
import mekanism.common.content.qio.SearchQueryParser.ISearchQuery;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.Holder;
import mekanism.api.chemical.Chemical;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds synced QIO fluids as read-only virtual entries directly to Mekanism's
 * own QIO item list. No extra panel or window is involved.
 */
@Mixin(value = QIOItemViewerContainer.class, remap = false)
public abstract class QIOItemViewerContainerMixin {
    @Shadow
    private ISearchQuery searchQuery;
    @Shadow
    private ListSortType sortType;
    @Shadow
    private SortDirection sortDirection;

    @Inject(method = "getQIOItemList", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioFluidDrive$appendFluidEntries(CallbackInfoReturnable<List<IScrollableSlot>> cir) {
        FluidNetworkSnapshot snapshot = ClientFluidState.get();
        ChemicalFrequencySnapshot chemicalSnapshot = ClientChemicalState.get();
        if (snapshot.fluids().isEmpty() && chemicalSnapshot.chemicals().isEmpty()) {
            return;
        }
        List<IScrollableSlot> original = cir.getReturnValue();
        List<IScrollableSlot> combined = new ArrayList<>(original.size() + snapshot.fluids().size() + chemicalSnapshot.chemicals().size());
        combined.addAll(original);
        for (StoredFluid stored : snapshot.fluids()) {
            FluidStack identity = new FluidStack(stored.key().fluid(), 1, stored.key().components());
            if (qioFluidDrive$matchesSearch(identity)) {
                combined.add(new FluidScrollableSlot(identity, stored.amount()));
            }
        }
        for (StoredChemical stored : chemicalSnapshot.chemicals()) {
            ChemicalStack identity = new ChemicalStack(stored.chemical(), 1);
            if (qioDrives$matchesChemicalSearch(stored.chemical())) {
                combined.add(new ChemicalScrollableSlot(stored.chemical(), stored.amount()));
            }
        }
        if (combined.size() == original.size()) {
            return;
        }
        // Sort item, fluid and chemical entries together with the same native comparator.
        sortType.sort(combined, sortDirection);
        cir.setReturnValue(combined);
    }

    private boolean qioFluidDrive$matchesSearch(FluidStack identity) {
        if (searchQuery == null || searchQuery.isInvalid()) {
            return true;
        }
        Minecraft minecraft = Minecraft.getInstance();
        // Build a stack whose custom name is the fluid's localized name. Passing it through
        // Mekanism's own search query keeps normal name searches and Just Enough Characters'
        // pinyin transformation (which instruments QueryType.matches) working identically.
        ItemStack probe = FluidUtil.getFilledBucket(new FluidStack(identity.getFluidHolder(), FluidType.BUCKET_VOLUME,
                identity.getComponentsPatch()));
        if (probe.isEmpty() || probe.is(Items.BUCKET)) {
            probe = new ItemStack(Items.BUCKET);
        } else {
            probe = probe.copyWithCount(1);
        }
        probe.set(DataComponents.CUSTOM_NAME, identity.getHoverName());
        return searchQuery.test(minecraft.level, minecraft.player, probe);
    }

    private boolean qioDrives$matchesChemicalSearch(Holder<Chemical> chemical) {
        if (searchQuery == null || searchQuery.isInvalid()) {
            return true;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack probe = new ItemStack(Items.BUCKET);
        probe.set(DataComponents.CUSTOM_NAME, new ChemicalStack(chemical, 1).getTextComponent());
        return searchQuery.test(minecraft.level, minecraft.player, probe);
    }

    @Inject(method = "onClick", at = @At("HEAD"), cancellable = true, remap = false)
    private void qioFluidDrive$protectFluidEntries(Supplier<IScrollableSlot> slotProvider, int button, boolean hasShiftDown,
            ItemStack heldItem, CallbackInfo ci) {
        if (slotProvider.get() instanceof FluidScrollableSlot fluidSlot) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && !hasShiftDown) {
                PacketDistributor.sendToServer(new TakeFluidPayload(fluidSlot.fluid()));
            }
            ci.cancel();
        } else if (slotProvider.get() instanceof ChemicalScrollableSlot chemicalSlot) {
            // Empty cursor deliberately does nothing for chemicals. Only a carried
            // dropper / chemical tank accepts an extraction via left click.
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && !hasShiftDown && ClientChemicalRendering.hasChemicalContainer(heldItem)) {
                PacketDistributor.sendToServer(new TakeChemicalPayload(chemicalSlot.chemicalStack()));
            }
            ci.cancel();
        }
    }
}
