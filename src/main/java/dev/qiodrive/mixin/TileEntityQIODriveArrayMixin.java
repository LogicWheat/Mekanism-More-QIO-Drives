package dev.qiodrive.mixin;

import dev.qiodrive.qio.FluidDriveModelProperties;
import dev.qiodrive.storage.ChemicalDriveAccess;
import dev.qiodrive.storage.ChemicalDriveContents;
import dev.qiodrive.storage.ChemicalDriveItem;
import dev.qiodrive.storage.FluidDriveContents;
import dev.qiodrive.storage.FluidDriveItem;
import dev.qiodrive.storage.RadioactiveDriveItem;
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
 * Tracks which QIO Drive Array slots hold fluid (copper), chemical (osmium), or
 * radioactive-material (osmium sides + lead center + yellow bars) drives.
 */
@Mixin(value = TileEntityQIODriveArray.class, remap = false)
public abstract class TileEntityQIODriveArrayMixin {
    @Unique
    private static final String qioDrives$FLUID_MASK_TAG = "QIODriveMask";
    @Unique
    private static final String qioDrives$CHEMICAL_MASK_TAG = "QIOChemicalDriveMask";
    @Unique
    private static final String qioDrives$RADIOACTIVE_MASK_TAG = "QIORadioactiveDriveMask";

    @Unique
    private byte[] qioDrives$fluidMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
    @Unique
    private byte[] qioDrives$chemicalMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
    @Unique
    private byte[] qioDrives$radioactiveMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
    @Unique
    private int qioDrives$prevFluidStatusHash = -1;
    @Unique
    private int qioDrives$prevChemicalStatusHash = -1;
    @Unique
    private int qioDrives$prevRadioactiveStatusHash = -1;

    @Shadow
    @Final
    private byte[] driveStatus;

    private static DriveStatus qioDrives$status(long amount, long capacity, int types, int typeCapacity) {
        if (amount >= capacity) {
            return DriveStatus.FULL;
        }
        if (types >= typeCapacity || amount >= capacity - capacity / 4L) {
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
        byte[] newRadioactiveMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
        boolean anyFluid = false;
        boolean anyChemical = false;
        boolean anyRadioactive = false;
        for (int i = 0; i < TileEntityQIODriveArray.DRIVE_SLOTS; i++) {
            QIODriveSlot slot = self.getDriveSlots().get(i);
            ItemStack stack = slot.getStack();
            QIODriveData nativeData = frequency == null ? null : frequency.getDriveData(slot.getKey());
            if (stack.getItem() instanceof FluidDriveItem drive) {
                newFluidMask[i] = (byte) (drive.getFluidTier().ordinal() + 1);
                anyFluid = true;
                if (nativeData != null) {
                    FluidDriveContents contents = drive.getContents(stack);
                    DriveStatus status = qioDrives$status(contents.totalAmount(), drive.getFluidTier().getCapacityMb(),
                            contents.typeCount(), drive.getFluidTier().getTypeCapacity());
                    driveStatus[i] = status.status();
                }
            } else if (stack.getItem() instanceof ChemicalDriveAccess drive) {
                int tierCode = 1;
                if (drive instanceof ChemicalDriveItem chemical) {
                    tierCode = chemical.getChemicalTier().ordinal() + 1;
                } else if (drive instanceof RadioactiveDriveItem radioactive) {
                    tierCode = radioactive.getChemicalTier().ordinal() + 1;
                }
                if (drive.isRadioactiveOnly()) {
                    newRadioactiveMask[i] = (byte) tierCode;
                    anyRadioactive = true;
                } else {
                    newChemicalMask[i] = (byte) tierCode;
                    anyChemical = true;
                }
                if (nativeData != null) {
                    ChemicalDriveContents contents = drive.getContents(stack);
                    DriveStatus status = qioDrives$status(contents.totalAmount(), drive.getCapacityMb(),
                            contents.typeCount(), drive.getTypeCapacity());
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
        if (!Arrays.equals(qioDrives$radioactiveMask, newRadioactiveMask)) {
            qioDrives$radioactiveMask = newRadioactiveMask;
            changed = true;
        }
        int statusHash = Arrays.hashCode(driveStatus);
        if (anyFluid) {
            if (statusHash != qioDrives$prevFluidStatusHash) {
                qioDrives$prevFluidStatusHash = statusHash;
                changed = true;
            }
        } else if (!anyFluid) {
            qioDrives$prevFluidStatusHash = -1;
        }
        if (anyChemical) {
            if (statusHash != qioDrives$prevChemicalStatusHash) {
                qioDrives$prevChemicalStatusHash = statusHash;
                changed = true;
            }
        } else if (!anyChemical) {
            qioDrives$prevChemicalStatusHash = -1;
        }
        if (anyRadioactive) {
            if (statusHash != qioDrives$prevRadioactiveStatusHash) {
                qioDrives$prevRadioactiveStatusHash = statusHash;
                changed = true;
            }
        } else if (!anyRadioactive) {
            qioDrives$prevRadioactiveStatusHash = -1;
        }
        cir.setReturnValue(changed);
    }

    @Inject(method = "getModelData", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioDrives$addMasksToModelData(CallbackInfoReturnable<ModelData> cir) {
        ModelData original = cir.getReturnValue();
        byte[] statuses = original.get(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY);
        byte[] fluidMask = Arrays.copyOf(qioDrives$fluidMask, qioDrives$fluidMask.length);
        byte[] chemicalMask = Arrays.copyOf(qioDrives$chemicalMask, qioDrives$chemicalMask.length);
        byte[] radioactiveMask = Arrays.copyOf(qioDrives$radioactiveMask, qioDrives$radioactiveMask.length);
        byte[] renderStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        byte[] fluidStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        byte[] chemicalStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        byte[] radioactiveStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        for (int i = 0; i < Math.min(renderStatus.length, fluidMask.length); i++) {
            if (fluidMask[i] != 0 || (i < chemicalMask.length && chemicalMask[i] != 0)
                    || (i < radioactiveMask.length && radioactiveMask[i] != 0)) {
                renderStatus[i] = 0;
            }
        }
        var builder = ModelData.builder()
                .with(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY, renderStatus)
                .with(FluidDriveModelProperties.FLUID_DRIVE_MASK, fluidMask)
                .with(FluidDriveModelProperties.FLUID_DRIVE_STATUS, fluidStatus)
                .with(FluidDriveModelProperties.CHEMICAL_DRIVE_MASK, chemicalMask)
                .with(FluidDriveModelProperties.CHEMICAL_DRIVE_STATUS, chemicalStatus)
                .with(FluidDriveModelProperties.RADIOACTIVE_DRIVE_MASK, radioactiveMask)
                .with(FluidDriveModelProperties.RADIOACTIVE_DRIVE_STATUS, radioactiveStatus);
        cir.setReturnValue(builder.build());
    }

    @Inject(method = "getReducedUpdateTag", at = @At("RETURN"), remap = false)
    private void qioDrives$writeMasksToUpdateTag(HolderLookup.Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        tag.putByteArray(qioDrives$FLUID_MASK_TAG, Arrays.copyOf(qioDrives$fluidMask, qioDrives$fluidMask.length));
        tag.putByteArray(qioDrives$CHEMICAL_MASK_TAG, Arrays.copyOf(qioDrives$chemicalMask, qioDrives$chemicalMask.length));
        tag.putByteArray(qioDrives$RADIOACTIVE_MASK_TAG, Arrays.copyOf(qioDrives$radioactiveMask, qioDrives$radioactiveMask.length));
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
        byte[] radioactive = tag.getByteArray(qioDrives$RADIOACTIVE_MASK_TAG);
        if (radioactive.length == TileEntityQIODriveArray.DRIVE_SLOTS && !Arrays.equals(radioactive, qioDrives$radioactiveMask)) {
            qioDrives$radioactiveMask = radioactive;
            changed = true;
        }
        if (changed) {
            ((TileEntityUpdateableInvoker) (Object) this).qioFluidDrive$updateModelData();
        }
    }
}
