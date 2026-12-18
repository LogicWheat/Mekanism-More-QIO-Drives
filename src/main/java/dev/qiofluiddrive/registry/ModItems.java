package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.storage.FluidDriveItem;
import dev.qiofluiddrive.storage.FluidDriveTier;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(QIOFluidDrive.NAMESPACE);

    public static final DeferredItem<FluidDriveItem> QIO_FLUID_DRIVE =
            ITEMS.registerItem(FluidDriveTier.BASE.getItemName(), props -> new FluidDriveItem(FluidDriveTier.BASE, props));
    public static final DeferredItem<FluidDriveItem> HYPER_DENSE_QIO_FLUID_DRIVE =
            ITEMS.registerItem(FluidDriveTier.HYPER_DENSE.getItemName(), props -> new FluidDriveItem(FluidDriveTier.HYPER_DENSE, props));
    public static final DeferredItem<FluidDriveItem> TIME_DILATING_QIO_FLUID_DRIVE =
            ITEMS.registerItem(FluidDriveTier.TIME_DILATING.getItemName(), props -> new FluidDriveItem(FluidDriveTier.TIME_DILATING, props));
    public static final DeferredItem<FluidDriveItem> SUPERMASSIVE_QIO_FLUID_DRIVE =
            ITEMS.registerItem(FluidDriveTier.SUPERMASSIVE.getItemName(), props -> new FluidDriveItem(FluidDriveTier.SUPERMASSIVE, props));

    private static final Map<FluidDriveTier, DeferredItem<FluidDriveItem>> BY_TIER;

    static {
        EnumMap<FluidDriveTier, DeferredItem<FluidDriveItem>> map = new EnumMap<>(FluidDriveTier.class);
        map.put(FluidDriveTier.BASE, QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.TIME_DILATING, TIME_DILATING_QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_FLUID_DRIVE);
        BY_TIER = Collections.unmodifiableMap(map);
    }

    public static DeferredItem<FluidDriveItem> get(FluidDriveTier tier) {
        return BY_TIER.get(tier);
    }

    public static Map<FluidDriveTier, DeferredItem<FluidDriveItem>> byTier() {
        return BY_TIER;
    }
}
