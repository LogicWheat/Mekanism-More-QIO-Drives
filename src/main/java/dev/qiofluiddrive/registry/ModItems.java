package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.storage.FluidDriveItem;
import dev.qiofluiddrive.storage.FluidDriveTier;
import dev.qiofluiddrive.storage.ChemicalDriveItem;
import dev.qiofluiddrive.storage.ChemicalDriveTier;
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

    public static final DeferredItem<ChemicalDriveItem> QIO_CHEMICAL_DRIVE =
            ITEMS.registerItem(ChemicalDriveTier.BASE.getItemName(), props -> new ChemicalDriveItem(ChemicalDriveTier.BASE, props));
    public static final DeferredItem<ChemicalDriveItem> HYPER_DENSE_QIO_CHEMICAL_DRIVE =
            ITEMS.registerItem(ChemicalDriveTier.HYPER_DENSE.getItemName(), props -> new ChemicalDriveItem(ChemicalDriveTier.HYPER_DENSE, props));
    public static final DeferredItem<ChemicalDriveItem> TIME_DILATING_QIO_CHEMICAL_DRIVE =
            ITEMS.registerItem(ChemicalDriveTier.TIME_DILATING.getItemName(), props -> new ChemicalDriveItem(ChemicalDriveTier.TIME_DILATING, props));
    public static final DeferredItem<ChemicalDriveItem> SUPERMASSIVE_QIO_CHEMICAL_DRIVE =
            ITEMS.registerItem(ChemicalDriveTier.SUPERMASSIVE.getItemName(), props -> new ChemicalDriveItem(ChemicalDriveTier.SUPERMASSIVE, props));

    private static final Map<FluidDriveTier, DeferredItem<FluidDriveItem>> BY_TIER;
    private static final Map<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> CHEMICAL_BY_TIER;

    static {
        EnumMap<FluidDriveTier, DeferredItem<FluidDriveItem>> map = new EnumMap<>(FluidDriveTier.class);
        map.put(FluidDriveTier.BASE, QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.TIME_DILATING, TIME_DILATING_QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_FLUID_DRIVE);
        BY_TIER = Collections.unmodifiableMap(map);

        EnumMap<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> chemicalMap = new EnumMap<>(ChemicalDriveTier.class);
        chemicalMap.put(ChemicalDriveTier.BASE, QIO_CHEMICAL_DRIVE);
        chemicalMap.put(ChemicalDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_CHEMICAL_DRIVE);
        chemicalMap.put(ChemicalDriveTier.TIME_DILATING, TIME_DILATING_QIO_CHEMICAL_DRIVE);
        chemicalMap.put(ChemicalDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_CHEMICAL_DRIVE);
        CHEMICAL_BY_TIER = Collections.unmodifiableMap(chemicalMap);
    }

    public static DeferredItem<FluidDriveItem> get(FluidDriveTier tier) {
        return BY_TIER.get(tier);
    }

    public static Map<FluidDriveTier, DeferredItem<FluidDriveItem>> byTier() {
        return BY_TIER;
    }

    public static DeferredItem<ChemicalDriveItem> getChemical(ChemicalDriveTier tier) {
        return CHEMICAL_BY_TIER.get(tier);
    }

    public static Map<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> chemicalByTier() {
        return CHEMICAL_BY_TIER;
    }
}
