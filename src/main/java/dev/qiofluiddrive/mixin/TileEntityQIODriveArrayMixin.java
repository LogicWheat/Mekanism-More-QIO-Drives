package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.qio.FluidDriveModelProperties;
import dev.qiofluiddrive.storage.ChemicalDriveContents;
import dev.qiofluiddrive.storage.ChemicalDriveItem;
import dev.qiofluiddrive.storage.ChemicalDriveTier;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.FluidDriveItem;
import java.util.Arrays;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.content.qio.QIODriveData;
import mekanism.common.inventory.slot.QIODriveSlot;
import mekanism.common.tile.base.TileEntityUpdateable;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tracks which QIO Drive Array slots hold fluid (copper) or chemical (osmium)
 * drives, syncs both masks, hides native grey models for those slots and
 * computes real fullness LED states for each family.
 */
@Mixin(value = TileEntityQIODriveArray.class, remap = false)
public abstract class TileEntityQIODriveArrayMixin {
    @Unique
    private static final String qioDrives$FLUID_MASK_TAG = "QIOFluidDriveMask";
    @Unique
    private static final String qioDrives$CHEMICAL_MASK_TAG = "QIOChemicalDriveMask";

    @Unique
    private byte[] qioDrives$fluidMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
    @Unique
    private byte[] qioDrives$chemicalMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
    @Unique
    private int qioDrives$prevFluidStatusHash = -1;
    @Unique
    private int qioDrives$prevChemicalStatusHash = -1;

    @Shadow
    @Final
    private byte[] driveStatus;

    private static DriveStatus qioDrives$status(long amount, long capacity, int types, int typeCapacity) {
        if (amount >= capacity) {
            return DriveStatus.FULL;
        }
        if (types >= typeCapacity || amount >= capacity * 3L / 4L) {
            return DriveStatus.NEAR_FULL;
        }
        return DriveStatus.READY;
    }

    @Inject(method = "onUpdateServer", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioDrives$updateDriveModels(@Nullable QIOFrequency frequency, CallbackInfoReturnable<Boolean> cir) {
        TileEntityQIODriveArray self = (TileEntityQIODriveArray) (Object) this;
        if (self.getLevel() == null || self.getLevel().isClientSide()
                || self.getLevel().getGameTime() % 10L != 0L) {
            return;
        }
        byte[] newFluidMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
        byte[] newChemicalMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
        boolean anyFluid = false;
        boolean anyChemical = false;
        for (int i = 0; i < TileEntityQIODriveArray.DRIVE_SLOTS; i++) {
            QIODriveSlot slot = self.getDriveSlots().get(i);
            ItemStack stack = slot.getStack();
            QIODriveData nativeData = frequency == null ? null : frequency.getDriveData(slot.getKey());
            if (stack.getItem() instanceof FluidDriveItem drive) {
                newFluidMask[i] = 1;
                anyFluid = true;
                if (nativeData != null) {
                    FluidDriveContents contents = drive.getContents(stack);
                    DriveStatus status = qioDrives$status(contents.totalAmount(), drive.getFluidTier().getCapacityMb(),
                            contents.typeCount(), drive.getFluidTier().getTypeCapacity());
                    driveStatus[i] = status.status();
                }
            } else if (stack.getItem() instanceof ChemicalDriveItem drive) {
                newChemicalMask[i] = 1;
                anyChemical = true;
                if (nativeData != null) {
                    ChemicalDriveContents contents = drive.getContents(stack);
                    ChemicalDriveTier tier = drive.getChemicalTier();
                    DriveStatus status = qioDrives$status(contents.totalAmount(), tier.getCapacityMb(),
                            contents.typeCount(), tier.getTypeCapacity());
                    driveStatus[i] = status.status();
                }
            }
        }
        boolean changed = cir.getReturnValueZ();
        if (!Arrays.equals(qioDrives$fluidMask, newFluidMask)) {
            qioDrives$fluidMask = newFluidMask;
            changed = true;
        }
        if (!Arrays.equals(qioDrives$chemicalMask, newChemicalMask)) {
            qioDrives$chemicalMask = newChemicalMask;
            changed = true;
        }
        int statusHash = Arrays.hashCode(driveStatus);
        if (anyFluid) {
            if (statusHash != qioDrives$prevFluidStatusHash) {
                qioDrives$prevFluidStatusHash = statusHash;
                changed = true;
            }
        } else {
            qioDrives$prevFluidStatusHash = -1;
        }
        if (anyChemical) {
            if (statusHash != qioDrives$prevChemicalStatusHash) {
                qioDrives$prevChemicalStatusHash = statusHash;
                changed = true;
            }
        } else {
            qioDrives$prevChemicalStatusHash = -1;
        }
        cir.setReturnValue(changed);
    }

    @Inject(method = "getModelData", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioDrives$addMasksToModelData(CallbackInfoReturnable<ModelData> cir) {
        ModelData original = cir.getReturnValue();
        byte[] statuses = original.get(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY);
        byte[] fluidMask = Arrays.copyOf(qioDrives$fluidMask, qioDrives$fluidMask.length);
        byte[] chemicalMask = Arrays.copyOf(qioDrives$chemicalMask, qioDrives$chemicalMask.length);
        byte[] renderStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        byte[] fluidStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        byte[] chemicalStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        for (int i = 0; i < Math.min(renderStatus.length, fluidMask.length); i++) {
            if (fluidMask[i] != 0 || (i < chemicalMask.length && chemicalMask[i] != 0)) {
                renderStatus[i] = 0;
            }
        }
        var builder = ModelData.builder()
                .with(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY, renderStatus)
                .with(FluidDriveModelProperties.FLUID_DRIVE_MASK, fluidMask)
                .with(FluidDriveModelProperties.FLUID_DRIVE_STATUS, fluidStatus)
                .with(FluidDriveModelProperties.CHEMICAL_DRIVE_MASK, chemicalMask)
                .with(FluidDriveModelProperties.CHEMICAL_DRIVE_STATUS, chemicalStatus);
        cir.setReturnValue(builder.build());
    }

    @Inject(method = "getReducedUpdateTag", at = @At("RETURN"), remap = false)
    private void qioDrives$writeMasksToUpdateTag(HolderLookup.Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        tag.putByteArray(qioDrives$FLUID_MASK_TAG, Arrays.copyOf(qioDrives$fluidMask, qioDrives$fluidMask.length));
        tag.putByteArray(qioDrives$CHEMICAL_MASK_TAG, Arrays.copyOf(qioDrives$chemicalMask, qioDrives$chemicalMask.length));
    }

    @Inject(method = "handleUpdateTag", at = @At("RETURN"), remap = false)
    private void qioDrives$readMasksFromUpdateTag(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci) {
        boolean changed = false;
        byte[] fluid = tag.getByteArray(qioDrives$FLUID_MASK_TAG);
        if (fluid.length == TileEntityQIODriveArray.DRIVE_SLOTS && !Arrays.equals(fluid, qioDrives$fluidMask)) {
            qioDrives$fluidMask = fluid;
            changed = true;
        }
        byte[] chemical = tag.getByteArray(qioDrives$CHEMICAL_MASK_TAG);
        if (chemical.length == TileEntityQIODriveArray.DRIVE_SLOTS && !Arrays.equals(chemical, qioDrives$chemicalMask)) {
            qioDrives$chemicalMask = chemical;
            changed = true;
        }
        if (changed) {
            ((TileEntityUpdateableInvoker) (Object) this).qioFluidDrive$updateModelData();
        }
    }
}
