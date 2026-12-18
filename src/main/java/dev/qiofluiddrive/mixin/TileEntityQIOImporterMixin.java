package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.port.FluidPortRouting;
import dev.qiofluiddrive.port.ChemicalPortRouting;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.tile.qio.TileEntityQIOImporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityQIOImporter.class, remap = false)
public abstract class TileEntityQIOImporterMixin {
    @Inject(method = "tryImport", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$importFluids(QIOFrequency frequency, CallbackInfo ci) {
        FluidPortRouting.importFluids((TileEntityQIOImporter) (Object) this, frequency);
        ChemicalPortRouting.importChemicals((TileEntityQIOImporter) (Object) this, frequency);
    }
}
