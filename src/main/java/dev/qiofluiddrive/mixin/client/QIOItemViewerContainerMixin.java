package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.client.ClientFluidState;
import dev.qiofluiddrive.client.FluidScrollableSlot;
import dev.qiofluiddrive.network.TakeFluidPayload;
import dev.qiofluiddrive.qio.FluidNetworkSnapshot;
import dev.qiofluiddrive.storage.StoredFluid;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.QIOItemViewerContainer.ListSortType;
import mekanism.common.inventory.container.QIOItemViewerContainer.SortDirection;
import mekanism.common.content.qio.SearchQueryParser.ISearchQuery;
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
        if (snapshot.fluids().isEmpty()) {
            return;
        }
        List<IScrollableSlot> original = cir.getReturnValue();
        List<IScrollableSlot> combined = new ArrayList<>(original.size() + snapshot.fluids().size());
        combined.addAll(original);
        for (StoredFluid stored : snapshot.fluids()) {
            FluidStack identity = new FluidStack(stored.key().fluid(), 1, stored.key().components());
            if (qioFluidDrive$matchesSearch(identity)) {
                combined.add(new FluidScrollableSlot(identity, stored.amount()));
            }
        }
        if (combined.size() == original.size()) {
            return;
        }
        // Sort item and fluid entries together with the same native comparator.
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

    @Inject(method = "onClick", at = @At("HEAD"), cancellable = true, remap = false)
    private void qioFluidDrive$protectFluidEntries(Supplier<IScrollableSlot> slotProvider, int button, boolean hasShiftDown,
            ItemStack heldItem, CallbackInfo ci) {
        if (slotProvider.get() instanceof FluidScrollableSlot fluidSlot) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && !hasShiftDown) {
                PacketDistributor.sendToServer(new TakeFluidPayload(fluidSlot.fluid()));
            }
            ci.cancel();
        }
    }
}
