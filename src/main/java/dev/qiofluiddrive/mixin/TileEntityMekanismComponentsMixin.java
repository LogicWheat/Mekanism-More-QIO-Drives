package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.port.ChemicalFilterHolder;
import dev.qiofluiddrive.port.ChemicalFilterSnapshot;
import dev.qiofluiddrive.port.FluidFilterHolder;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import dev.qiofluiddrive.registry.ModDataComponents;
import java.util.ArrayList;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saves our filter lists through Mekanism's native implicit block-item component
 * path, alongside MekanismDataComponents.FILTER_AWARE. Middle-clicking a QIO port
 * copies these components; placing it restores them here.
 */
@Mixin(value = TileEntityMekanism.class, remap = false)
public abstract class TileEntityMekanismComponentsMixin {
    @Inject(method = "collectImplicitComponents", at = @At("RETURN"), remap = false)
    private void qioDrives$collectFilterComponents(DataComponentMap.Builder builder, CallbackInfo ci) {
        if ((Object) this instanceof TileEntityQIOFilterHandler tile) {
            FluidFilterHolder fluidHolder = (FluidFilterHolder) tile;
            if (!fluidHolder.qioFluidDrive$getFluidFilters().isEmpty()) {
                builder.set(ModDataComponents.FLUID_FILTERS.get(), new FluidFilterSnapshot(fluidHolder.qioFluidDrive$getFluidFilters()));
            }
            ChemicalFilterHolder chemicalHolder = (ChemicalFilterHolder) tile;
            if (!chemicalHolder.qioDrives$getChemicalFilters().isEmpty()) {
                builder.set(ModDataComponents.CHEMICAL_FILTERS.get(),
                        new ChemicalFilterSnapshot(chemicalHolder.qioDrives$getChemicalFilters()));
            }
        }
    }

    @Inject(method = "applyImplicitComponents", at = @At("RETURN"), remap = false)
    private void qioDrives$applyFilterComponents(@Coerce Object input, CallbackInfo ci) {
        if ((Object) this instanceof TileEntityQIOFilterHandler tile) {
            FluidFilterSnapshot fluid = qioDrives$readComponent(input, ModDataComponents.FLUID_FILTERS.get());
            if (fluid != null) {
                ((FluidFilterHolder) tile).qioFluidDrive$setFluidFilters(new ArrayList<>(fluid.filters()));
            }
            ChemicalFilterSnapshot chemical = qioDrives$readComponent(input, ModDataComponents.CHEMICAL_FILTERS.get());
            if (chemical != null) {
                ((ChemicalFilterHolder) tile).qioDrives$setChemicalFilters(new ArrayList<>(chemical.filters()));
            }
        }
    }

    /**
     * DataComponentInput is a protected nested vanilla interface. The Mixin handler
     * receives it as Object; invoke its public get(DataComponentType) reflectively so
     * this class still compiles in the mod's own package.
     */
    @SuppressWarnings("unchecked")
    private static <T> T qioDrives$readComponent(Object input, DataComponentType<T> type) {
        try {
            var method = input.getClass().getMethod("get", DataComponentType.class);
            method.setAccessible(true);
            return (T) method.invoke(input, type);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to read QIO Drives filter component from block item", e);
        }
    }
}
