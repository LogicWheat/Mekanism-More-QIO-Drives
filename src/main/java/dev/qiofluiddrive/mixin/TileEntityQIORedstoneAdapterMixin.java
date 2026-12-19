package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.qio.ChemicalFrequencyStorage;
import dev.qiofluiddrive.qio.ChemicalQIO;
import dev.qiofluiddrive.qio.FluidFrequencyStorage;
import dev.qiofluiddrive.qio.FluidQIO;
import dev.qiofluiddrive.redstone.RedstoneAdapterFilterDisplay;
import dev.qiofluiddrive.storage.FluidKey;
import dev.qiofluiddrive.storage.StoredFluid;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.lib.inventory.HashedItem;
import mekanism.common.tile.qio.TileEntityQIORedstoneAdapter;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes the native redstone adapter count QIO fluids/chemicals when its target is a synthetic display stack. */
@Mixin(value = TileEntityQIORedstoneAdapter.class, remap = false)
public abstract class TileEntityQIORedstoneAdapterMixin {
    @Shadow
    private HashedItem itemType;
    @Shadow
    private boolean fuzzy;

    @Inject(method = "getStored", at = @At("HEAD"), cancellable = true, remap = false)
    private void qioDrives$getStoredFluidOrChemical(QIOFrequency frequency, CallbackInfoReturnable<Long> cir) {
        if (itemType == null) {
            return;
        }
        ItemStack display = itemType.getInternalStack();
        FluidKey fluidKey = RedstoneAdapterFilterDisplay.fluidKey(display);
        if (fluidKey != null) {
            if (frequency == null) {
                cir.setReturnValue(0L);
                return;
            }
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            if (storage == null) {
                cir.setReturnValue(0L);
                return;
            }
            long stored = 0;
            if (fuzzy) {
                for (StoredFluid entry : storage.snapshot()) {
                    if (entry.key().fluid().equals(fluidKey.fluid())) {
                        stored += entry.amount();
                    }
                }
            } else {
                stored = storage.getStored(fluidKey.createStack());
            }
            cir.setReturnValue(stored);
            return;
        }
        Holder<Chemical> chemical = RedstoneAdapterFilterDisplay.chemicalKey(display);
        if (chemical != null) {
            if (frequency == null) {
                cir.setReturnValue(0L);
                return;
            }
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            cir.setReturnValue(storage == null ? 0L : storage.getStored(new ChemicalStack(chemical, 1)));
        }
    }
}
