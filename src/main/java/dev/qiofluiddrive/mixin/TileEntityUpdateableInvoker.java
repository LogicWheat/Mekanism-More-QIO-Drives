package dev.qiofluiddrive.mixin;

import mekanism.common.tile.base.TileEntityUpdateable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes Mekanism's protected model-data refresh so synced mask changes take effect immediately. */
@Mixin(value = TileEntityUpdateable.class, remap = false)
public interface TileEntityUpdateableInvoker {
    @Invoker("updateModelData")
    void qioFluidDrive$updateModelData();
}
