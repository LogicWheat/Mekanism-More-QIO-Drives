package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.port.ChemicalFilterSnapshot;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import dev.qiofluiddrive.storage.ChemicalDriveContents;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.FluidKey;
import dev.qiofluiddrive.storage.StoredChemical;
import dev.qiofluiddrive.storage.StoredFluid;
import java.util.List;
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
            DeferredRegister.createDataComponents(QIOFluidDrive.NAMESPACE);

    /** Compact UUID -> long count index, mirroring Mekanism's native DRIVE_CONTENTS layout. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluidDriveContents>> FLUID_CONTENTS =
            DATA_COMPONENTS.registerComponentType("fluid_drive_index", builder -> builder
                    .persistent(FluidDriveContents.CODEC)
                    .networkSynchronized(FluidDriveContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChemicalDriveContents>> CHEMICAL_CONTENTS =
            DATA_COMPONENTS.registerComponentType("chemical_drive_index", builder -> builder
                    .persistent(ChemicalDriveContents.CODEC)
                    .networkSynchronized(ChemicalDriveContents.STREAM_CODEC));

    /** Legacy 1.0.0 direct-entry components: read and migrate old drives to the UUID index on the server thread. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<StoredFluid>>> LEGACY_FLUID_CONTENTS =
            DATA_COMPONENTS.registerComponentType("fluid_contents", builder -> builder
                    .persistent(StoredFluid.CODEC.listOf())
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(StoredFluid.CODEC.listOf())));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<StoredChemical>>> LEGACY_CHEMICAL_CONTENTS =
            DATA_COMPONENTS.registerComponentType("chemical_contents", builder -> builder
                    .persistent(StoredChemical.CODEC.listOf())
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(StoredChemical.CODEC.listOf())));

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
