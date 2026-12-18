package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.ChemicalDriveContents;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import dev.qiofluiddrive.port.ChemicalFilterSnapshot;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    private ModDataComponents() {
    }

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(QIOFluidDrive.NAMESPACE);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluidDriveContents>> FLUID_CONTENTS =
            DATA_COMPONENTS.registerComponentType("fluid_contents", builder -> builder
                    .persistent(FluidDriveContents.CODEC)
                    .networkSynchronized(FluidDriveContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChemicalDriveContents>> CHEMICAL_CONTENTS =
            DATA_COMPONENTS.registerComponentType("chemical_contents", builder -> builder
                    .persistent(ChemicalDriveContents.CODEC)
                    .networkSynchronized(ChemicalDriveContents.STREAM_CODEC));

    /** Implicit block-pick component: same mechanism as Mekanism's native FILTER_AWARE. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluidFilterSnapshot>> FLUID_FILTERS =
            DATA_COMPONENTS.registerComponentType("fluid_filters", builder -> builder
                    .persistent(FluidFilterSnapshot.CODEC)
                    .networkSynchronized(FluidFilterSnapshot.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChemicalFilterSnapshot>> CHEMICAL_FILTERS =
            DATA_COMPONENTS.registerComponentType("chemical_filters", builder -> builder
                    .persistent(ChemicalFilterSnapshot.CODEC)
                    .networkSynchronized(ChemicalFilterSnapshot.STREAM_CODEC));
}
