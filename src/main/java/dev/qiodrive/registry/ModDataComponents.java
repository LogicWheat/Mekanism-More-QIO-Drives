package dev.qiodrive.registry;

import dev.qiodrive.QIODrive;
import dev.qiodrive.port.ChemicalFilterSnapshot;
import dev.qiodrive.port.FluidFilterSnapshot;
import dev.qiodrive.storage.ChemicalDriveContents;
import dev.qiodrive.storage.FluidDriveContents;
import dev.qiodrive.storage.FluidKey;
import mekanism.api.chemical.Chemical;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    private ModDataComponents() {
    }

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(QIODrive.NAMESPACE);

    /** Compact UUID -> long count index, mirroring Mekanism's native DRIVE_CONTENTS layout. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluidDriveContents>> FLUID_CONTENTS =
            DATA_COMPONENTS.registerComponentType("fluid_drive_index", builder -> builder
                    .persistent(FluidDriveContents.CODEC)
                    .networkSynchronized(FluidDriveContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChemicalDriveContents>> CHEMICAL_CONTENTS =
            DATA_COMPONENTS.registerComponentType("chemical_drive_index", builder -> builder
                    .persistent(ChemicalDriveContents.CODEC)
                    .networkSynchronized(ChemicalDriveContents.STREAM_CODEC));

    /** Typed keys stored only inside synthetic lookup carriers in Mekanism's global QIO type cache. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluidKey>> FLUID_TYPE_KEY =
            DATA_COMPONENTS.registerComponentType("fluid_type_key", builder -> builder
                    .persistent(FluidKey.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(FluidKey.CODEC)));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<Chemical>>> CHEMICAL_TYPE_KEY =
            DATA_COMPONENTS.registerComponentType("chemical_type_key", builder -> builder
                    .persistent(Chemical.HOLDER_CODEC)
                    .networkSynchronized(Chemical.HOLDER_STREAM_CODEC));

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
