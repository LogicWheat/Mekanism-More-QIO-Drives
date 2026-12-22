package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.config.QIODrivesConfig;
import dev.qiofluiddrive.storage.FluidDriveItem;
import dev.qiofluiddrive.storage.FluidDriveTier;
import dev.qiofluiddrive.storage.ChemicalDriveItem;
import dev.qiofluiddrive.storage.ChemicalDriveTier;
import dev.qiofluiddrive.storage.RadioactiveDriveItem;
import java.util.Collections;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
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

    public static final DeferredItem<RadioactiveDriveItem> QIO_RADIOACTIVE_DRIVE =
            ITEMS.registerItem(radioactiveItemName(ChemicalDriveTier.BASE), props -> new RadioactiveDriveItem(ChemicalDriveTier.BASE, props));
    public static final DeferredItem<RadioactiveDriveItem> HYPER_DENSE_QIO_RADIOACTIVE_DRIVE =
            ITEMS.registerItem(radioactiveItemName(ChemicalDriveTier.HYPER_DENSE), props -> new RadioactiveDriveItem(ChemicalDriveTier.HYPER_DENSE, props));
    public static final DeferredItem<RadioactiveDriveItem> TIME_DILATING_QIO_RADIOACTIVE_DRIVE =
            ITEMS.registerItem(radioactiveItemName(ChemicalDriveTier.TIME_DILATING), props -> new RadioactiveDriveItem(ChemicalDriveTier.TIME_DILATING, props));
    public static final DeferredItem<RadioactiveDriveItem> SUPERMASSIVE_QIO_RADIOACTIVE_DRIVE =
            ITEMS.registerItem(radioactiveItemName(ChemicalDriveTier.SUPERMASSIVE), props -> new RadioactiveDriveItem(ChemicalDriveTier.SUPERMASSIVE, props));

    private static final Map<FluidDriveTier, DeferredItem<FluidDriveItem>> BY_TIER;
    private static final Map<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> CHEMICAL_BY_TIER;
    private static final Map<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> RADIOACTIVE_BY_TIER;

    private static String radioactiveItemName(ChemicalDriveTier tier) {
        return tier.getItemName().replace("chemical_drive", "radioactive_drive");
    }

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

        EnumMap<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> radioactiveMap = new EnumMap<>(ChemicalDriveTier.class);
        radioactiveMap.put(ChemicalDriveTier.BASE, QIO_RADIOACTIVE_DRIVE);
        radioactiveMap.put(ChemicalDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_RADIOACTIVE_DRIVE);
        radioactiveMap.put(ChemicalDriveTier.TIME_DILATING, TIME_DILATING_QIO_RADIOACTIVE_DRIVE);
        radioactiveMap.put(ChemicalDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_RADIOACTIVE_DRIVE);
        RADIOACTIVE_BY_TIER = Collections.unmodifiableMap(radioactiveMap);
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

    public static DeferredItem<RadioactiveDriveItem> getRadioactive(ChemicalDriveTier tier) {
        return RADIOACTIVE_BY_TIER.get(tier);
    }

    public static Map<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> radioactiveByTier() {
        return RADIOACTIVE_BY_TIER;
    }

    /** Default drive stacks belonging to disabled families, used to hide them from recipe viewers. */
    public static List<ItemStack> disabledDriveStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        if (!QIODrivesConfig.isFluidDrivesEnabled()) {
            for (FluidDriveTier tier : FluidDriveTier.values()) {
                stacks.add(new ItemStack(get(tier).get()));
            }
        }
        if (!QIODrivesConfig.isChemicalDrivesEnabled()) {
            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                stacks.add(new ItemStack(getChemical(tier).get()));
            }
        }
        if (!QIODrivesConfig.isRadioactiveDrivesEnabled()) {
            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                stacks.add(new ItemStack(getRadioactive(tier).get()));
            }
        }
        return stacks;
    }

    public static boolean isDriveDisabled(net.minecraft.world.item.Item item) {
        if (!QIODrivesConfig.isFluidDrivesEnabled()) {
            for (FluidDriveTier tier : FluidDriveTier.values()) {
                if (item == get(tier).get()) {
                    return true;
                }
            }
        }
        if (!QIODrivesConfig.isChemicalDrivesEnabled()) {
            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                if (item == getChemical(tier).get()) {
                    return true;
                }
            }
        }
        if (!QIODrivesConfig.isRadioactiveDrivesEnabled()) {
            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                if (item == getRadioactive(tier).get()) {
                    return true;
                }
            }
        }
        return false;
    }
}
