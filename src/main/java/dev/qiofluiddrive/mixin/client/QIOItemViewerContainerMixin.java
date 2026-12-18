package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.client.ClientFluidState;
import dev.qiofluiddrive.client.FluidScrollableSlot;
import dev.qiofluiddrive.qio.FluidNetworkSnapshot;
import dev.qiofluiddrive.storage.StoredFluid;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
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
            combined.add(new FluidScrollableSlot(identity, stored.amount()));
        }
        cir.setReturnValue(combined);
    }

    @Inject(method = "onClick", at = @At("HEAD"), cancellable = true, remap = false)
    private void qioFluidDrive$protectFluidEntries(Supplier<IScrollableSlot> slotProvider, int button, boolean hasShiftDown,
            ItemStack heldItem, CallbackInfo ci) {
        // Fluid entries are display-only: never send item-take packets for them.
        if (slotProvider.get() instanceof FluidScrollableSlot && (hasShiftDown || heldItem.isEmpty())) {
            ci.cancel();
        }
    }
}
