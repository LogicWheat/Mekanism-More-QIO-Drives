package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.qio.FluidFrequencyAccess;
import dev.qiofluiddrive.qio.FluidFrequencyStorage;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.content.qio.QIODriveData.QIODriveKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = QIOFrequency.class, remap = false)
public abstract class QIOFrequencyMixin implements FluidFrequencyAccess {
    @Unique
    private FluidFrequencyStorage qioFluidDrive$fluidStorage;

    @Override
    public FluidFrequencyStorage qioFluidDrive$getFluidStorage() {
        if (qioFluidDrive$fluidStorage == null) {
            qioFluidDrive$fluidStorage = new FluidFrequencyStorage((QIOFrequency) (Object) this);
        }
        return qioFluidDrive$fluidStorage;
    }

    @Inject(method = "addDrive", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$onDriveAdded(QIODriveKey key, CallbackInfo ci) {
        qioFluidDrive$getFluidStorage().onDriveAdded(key);
    }

    @Inject(method = "removeDrive", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$onDriveRemoved(QIODriveKey key, boolean updateItemMap, CallbackInfo ci) {
        qioFluidDrive$getFluidStorage().onDriveRemoved(key);
    }
}
