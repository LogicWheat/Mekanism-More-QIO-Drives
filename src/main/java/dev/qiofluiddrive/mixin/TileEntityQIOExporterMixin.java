package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.port.FluidPortRouting;
import dev.qiofluiddrive.port.ChemicalPortRouting;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.tile.qio.TileEntityQIOExporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityQIOExporter.class, remap = false)
public abstract class TileEntityQIOExporterMixin {
    @Inject(method = "tryEject", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$exportFluids(QIOFrequency frequency, CallbackInfo ci) {
        FluidPortRouting.exportFluids((TileEntityQIOExporter) (Object) this, frequency);
        ChemicalPortRouting.exportChemicals((TileEntityQIOExporter) (Object) this, frequency);
    }
}
