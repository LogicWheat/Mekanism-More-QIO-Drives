package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.qio.FluidDriveModelProperties;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.FluidDriveItem;
import java.util.Arrays;
import mekanism.common.tile.base.TileEntityUpdateable;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.content.qio.QIODriveData;
import mekanism.common.content.qio.QIODriveData.QIODriveKey;
import mekanism.common.inventory.slot.QIODriveSlot;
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
 * Tracks which QIO Drive Array slots contain our fluid drives, syncs that mask
 * to clients and exposes it in the block entity's model data. We also replace
 * Mekanism's meaningless 0/0 item-fullness status for fluid slots with actual
 * fluid fullness so the LED colour matches the stored amount.
 */
@Mixin(value = TileEntityQIODriveArray.class, remap = false)
public abstract class TileEntityQIODriveArrayMixin {
    @Unique
    private static final String qioFluidDrive$MASK_TAG = "QIOFluidDriveMask";

    @Unique
    private byte[] qioFluidDrive$copperMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
    @Unique
    private int qioFluidDrive$prevFluidStatusHash = -1;

    @Shadow
    @Final
    private byte[] driveStatus;

    @Inject(method = "onUpdateServer", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioFluidDrive$updateCopperModel(@Nullable QIOFrequency frequency,
            CallbackInfoReturnable<Boolean> cir) {
        TileEntityQIODriveArray self = (TileEntityQIODriveArray) (Object) this;
        if (self.getLevel() == null || self.getLevel().isClientSide()
                || self.getLevel().getGameTime() % 10L != 0L) {
            return;
        }
        byte[] newMask = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
        boolean anyCopper = false;
        for (int i = 0; i < TileEntityQIODriveArray.DRIVE_SLOTS; i++) {
            QIODriveSlot slot = self.getDriveSlots().get(i);
            ItemStack stack = slot.getStack();
            if (stack.getItem() instanceof FluidDriveItem drive) {
                newMask[i] = 1;
                anyCopper = true;
                QIODriveData nativeData = frequency == null ? null : frequency.getDriveData(slot.getKey());
                if (nativeData != null) {
                    // The native item status is always FULL for a zero-capacity fluid drive. Replace it
                    // with the real fluid fullness while keeping Mekanism's LED semantics.
                    FluidDriveContents contents = drive.getContents(stack);
                    long amount = contents.totalAmount();
                    long capacity = drive.getFluidTier().getCapacityMb();
                    int types = contents.typeCount();
                    int typeCapacity = drive.getFluidTier().getTypeCapacity();
                    DriveStatus status;
                    if (amount >= capacity) {
                        status = DriveStatus.FULL;
                    } else if (types >= typeCapacity || amount >= capacity * 3L / 4L) {
                        status = DriveStatus.NEAR_FULL;
                    } else {
                        status = DriveStatus.READY;
                    }
                    driveStatus[i] = status.status();
                }
            }
        }
        boolean changed = cir.getReturnValueZ();
        if (!Arrays.equals(qioFluidDrive$copperMask, newMask)) {
            qioFluidDrive$copperMask = newMask;
            changed = true;
        }
        if (anyCopper) {
            int statusHash = Arrays.hashCode(driveStatus);
            if (statusHash != qioFluidDrive$prevFluidStatusHash) {
                qioFluidDrive$prevFluidStatusHash = statusHash;
                changed = true;
            }
        } else {
            qioFluidDrive$prevFluidStatusHash = -1;
        }
        cir.setReturnValue(changed);
    }

    @Inject(method = "getModelData", at = @At("RETURN"), cancellable = true, remap = false)
    private void qioFluidDrive$addMaskToModelData(CallbackInfoReturnable<ModelData> cir) {
        ModelData original = cir.getReturnValue();
        byte[] statuses = original.get(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY);
        byte[] mask = Arrays.copyOf(qioFluidDrive$copperMask, qioFluidDrive$copperMask.length);
        byte[] renderStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        byte[] copperStatus = statuses == null ? new byte[0] : Arrays.copyOf(statuses, statuses.length);
        for (int i = 0; i < Math.min(mask.length, renderStatus.length); i++) {
            if (mask[i] != 0) {
                // Hide Mekanism's own grey drive in this slot; our baked-model hook
                // draws the copper-cased geometry using FLUID_DRIVE_STATUS instead.
                renderStatus[i] = 0;
            }
        }
        var builder = ModelData.builder()
                .with(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY, renderStatus)
                .with(FluidDriveModelProperties.FLUID_DRIVE_MASK, Arrays.copyOf(qioFluidDrive$copperMask, qioFluidDrive$copperMask.length))
                .with(FluidDriveModelProperties.FLUID_DRIVE_STATUS, copperStatus);
        cir.setReturnValue(builder.build());
    }

    @Inject(method = "getReducedUpdateTag", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$writeMaskToUpdateTag(HolderLookup.Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
        cir.getReturnValue().putByteArray(qioFluidDrive$MASK_TAG,
                Arrays.copyOf(qioFluidDrive$copperMask, qioFluidDrive$copperMask.length));
    }

    @Inject(method = "handleUpdateTag", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$readMaskFromUpdateTag(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci) {
        byte[] sent = tag.getByteArray(qioFluidDrive$MASK_TAG);
        if (sent.length == TileEntityQIODriveArray.DRIVE_SLOTS && !Arrays.equals(sent, qioFluidDrive$copperMask)) {
            qioFluidDrive$copperMask = sent;
            ((TileEntityUpdateableInvoker) (Object) this).qioFluidDrive$updateModelData();
        }
    }
}
