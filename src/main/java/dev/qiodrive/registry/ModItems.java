package dev.qiodrive.registry;

import dev.qiodrive.QIODrive;
import dev.qiodrive.config.QIODrivesConfig;
import dev.qiodrive.storage.FluidDriveItem;
import dev.qiodrive.storage.FluidDriveTier;
import dev.qiodrive.storage.ChemicalDriveItem;
import dev.qiodrive.storage.ChemicalDriveTier;
import dev.qiodrive.storage.RadioactiveDriveItem;
import java.util.Collections;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

public final class ModItems {
    private ModItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(QIODrive.NAMESPACE);
    private static final boolean EXTRAS_AVAILABLE = ModList.get().isLoaded("mekanism_extras");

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

    // Optional Mekanism Extras tiers. These items are only registered when Mekanism Extras is installed.
    @Nullable public static final DeferredItem<FluidDriveItem> COLLAPSE_QIO_FLUID_DRIVE = registerExtraFluid(FluidDriveTier.COLLAPSE);
    @Nullable public static final DeferredItem<FluidDriveItem> GAMMA_QIO_FLUID_DRIVE = registerExtraFluid(FluidDriveTier.GAMMA);
    @Nullable public static final DeferredItem<FluidDriveItem> BLACK_HOLE_QIO_FLUID_DRIVE = registerExtraFluid(FluidDriveTier.BLACK_HOLE);
    @Nullable public static final DeferredItem<FluidDriveItem> SINGULARITY_QIO_FLUID_DRIVE = registerExtraFluid(FluidDriveTier.SINGULARITY);

    @Nullable public static final DeferredItem<ChemicalDriveItem> COLLAPSE_QIO_CHEMICAL_DRIVE = registerExtraChemical(ChemicalDriveTier.COLLAPSE);
    @Nullable public static final DeferredItem<ChemicalDriveItem> GAMMA_QIO_CHEMICAL_DRIVE = registerExtraChemical(ChemicalDriveTier.GAMMA);
    @Nullable public static final DeferredItem<ChemicalDriveItem> BLACK_HOLE_QIO_CHEMICAL_DRIVE = registerExtraChemical(ChemicalDriveTier.BLACK_HOLE);
    @Nullable public static final DeferredItem<ChemicalDriveItem> SINGULARITY_QIO_CHEMICAL_DRIVE = registerExtraChemical(ChemicalDriveTier.SINGULARITY);

    @Nullable public static final DeferredItem<RadioactiveDriveItem> COLLAPSE_QIO_RADIOACTIVE_DRIVE = registerExtraRadioactive(ChemicalDriveTier.COLLAPSE);
    @Nullable public static final DeferredItem<RadioactiveDriveItem> GAMMA_QIO_RADIOACTIVE_DRIVE = registerExtraRadioactive(ChemicalDriveTier.GAMMA);
    @Nullable public static final DeferredItem<RadioactiveDriveItem> BLACK_HOLE_QIO_RADIOACTIVE_DRIVE = registerExtraRadioactive(ChemicalDriveTier.BLACK_HOLE);
    @Nullable public static final DeferredItem<RadioactiveDriveItem> SINGULARITY_QIO_RADIOACTIVE_DRIVE = registerExtraRadioactive(ChemicalDriveTier.SINGULARITY);

    private static final Map<FluidDriveTier, DeferredItem<FluidDriveItem>> BY_TIER;
    private static final Map<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> CHEMICAL_BY_TIER;
    private static final Map<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> RADIOACTIVE_BY_TIER;

    private static String radioactiveItemName(ChemicalDriveTier tier) {
        return tier.getItemName().replace("chemical_drive", "radioactive_drive");
    }

    @Nullable
    private static DeferredItem<FluidDriveItem> registerExtraFluid(FluidDriveTier tier) {
        return EXTRAS_AVAILABLE
                ? ITEMS.registerItem(tier.getItemName(), props -> new FluidDriveItem(tier, props))
                : null;
    }

    @Nullable
    private static DeferredItem<ChemicalDriveItem> registerExtraChemical(ChemicalDriveTier tier) {
        return EXTRAS_AVAILABLE
                ? ITEMS.registerItem(tier.getItemName(), props -> new ChemicalDriveItem(tier, props))
                : null;
    }

    @Nullable
    private static DeferredItem<RadioactiveDriveItem> registerExtraRadioactive(ChemicalDriveTier tier) {
        return EXTRAS_AVAILABLE
                ? ITEMS.registerItem(radioactiveItemName(tier), props -> new RadioactiveDriveItem(tier, props))
                : null;
    }

    /** Whether the four optional Mekanism Extras tiers were registered at startup. */
    public static boolean extrasAvailable() {
        return EXTRAS_AVAILABLE;
    }

    /** Whether the tier belongs to the four optional Mekanism Extras tiers. */
    public static boolean isExtrasTier(FluidDriveTier tier) {
        return tier.ordinal() >= FluidDriveTier.COLLAPSE.ordinal();
    }

    /** Whether the tier belongs to the four optional Mekanism Extras tiers. */
    public static boolean isExtrasTier(ChemicalDriveTier tier) {
        return tier.ordinal() >= ChemicalDriveTier.COLLAPSE.ordinal();
    }

    static {
        EnumMap<FluidDriveTier, DeferredItem<FluidDriveItem>> map = new EnumMap<>(FluidDriveTier.class);
        map.put(FluidDriveTier.BASE, QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.TIME_DILATING, TIME_DILATING_QIO_FLUID_DRIVE);
        map.put(FluidDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_FLUID_DRIVE);
        if (EXTRAS_AVAILABLE) {
            map.put(FluidDriveTier.COLLAPSE, COLLAPSE_QIO_FLUID_DRIVE);
            map.put(FluidDriveTier.GAMMA, GAMMA_QIO_FLUID_DRIVE);
            map.put(FluidDriveTier.BLACK_HOLE, BLACK_HOLE_QIO_FLUID_DRIVE);
            map.put(FluidDriveTier.SINGULARITY, SINGULARITY_QIO_FLUID_DRIVE);
        }
        BY_TIER = Collections.unmodifiableMap(map);

        EnumMap<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> chemicalMap = new EnumMap<>(ChemicalDriveTier.class);
        chemicalMap.put(ChemicalDriveTier.BASE, QIO_CHEMICAL_DRIVE);
        chemicalMap.put(ChemicalDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_CHEMICAL_DRIVE);
        chemicalMap.put(ChemicalDriveTier.TIME_DILATING, TIME_DILATING_QIO_CHEMICAL_DRIVE);
        chemicalMap.put(ChemicalDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_CHEMICAL_DRIVE);
        if (EXTRAS_AVAILABLE) {
            chemicalMap.put(ChemicalDriveTier.COLLAPSE, COLLAPSE_QIO_CHEMICAL_DRIVE);
            chemicalMap.put(ChemicalDriveTier.GAMMA, GAMMA_QIO_CHEMICAL_DRIVE);
            chemicalMap.put(ChemicalDriveTier.BLACK_HOLE, BLACK_HOLE_QIO_CHEMICAL_DRIVE);
            chemicalMap.put(ChemicalDriveTier.SINGULARITY, SINGULARITY_QIO_CHEMICAL_DRIVE);
        }
        CHEMICAL_BY_TIER = Collections.unmodifiableMap(chemicalMap);

        EnumMap<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> radioactiveMap = new EnumMap<>(ChemicalDriveTier.class);
        radioactiveMap.put(ChemicalDriveTier.BASE, QIO_RADIOACTIVE_DRIVE);
        radioactiveMap.put(ChemicalDriveTier.HYPER_DENSE, HYPER_DENSE_QIO_RADIOACTIVE_DRIVE);
        radioactiveMap.put(ChemicalDriveTier.TIME_DILATING, TIME_DILATING_QIO_RADIOACTIVE_DRIVE);
        radioactiveMap.put(ChemicalDriveTier.SUPERMASSIVE, SUPERMASSIVE_QIO_RADIOACTIVE_DRIVE);
        if (EXTRAS_AVAILABLE) {
            radioactiveMap.put(ChemicalDriveTier.COLLAPSE, COLLAPSE_QIO_RADIOACTIVE_DRIVE);
            radioactiveMap.put(ChemicalDriveTier.GAMMA, GAMMA_QIO_RADIOACTIVE_DRIVE);
            radioactiveMap.put(ChemicalDriveTier.BLACK_HOLE, BLACK_HOLE_QIO_RADIOACTIVE_DRIVE);
            radioactiveMap.put(ChemicalDriveTier.SINGULARITY, SINGULARITY_QIO_RADIOACTIVE_DRIVE);
        }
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
        boolean extrasEnabled = QIODrivesConfig.isExtrasDrivesEnabled();
        if (!QIODrivesConfig.isFluidDrivesEnabled()) {
            for (DeferredItem<FluidDriveItem> item : BY_TIER.values()) {
                stacks.add(new ItemStack(item.get()));
            }
        } else if (!extrasEnabled) {
            for (Map.Entry<FluidDriveTier, DeferredItem<FluidDriveItem>> entry : BY_TIER.entrySet()) {
                if (isExtrasTier(entry.getKey())) {
                    stacks.add(new ItemStack(entry.getValue().get()));
                }
            }
        }
        if (!QIODrivesConfig.isChemicalDrivesEnabled()) {
            for (DeferredItem<ChemicalDriveItem> item : CHEMICAL_BY_TIER.values()) {
                stacks.add(new ItemStack(item.get()));
            }
        } else if (!extrasEnabled) {
            for (Map.Entry<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> entry : CHEMICAL_BY_TIER.entrySet()) {
                if (isExtrasTier(entry.getKey())) {
                    stacks.add(new ItemStack(entry.getValue().get()));
                }
            }
        }
        if (!QIODrivesConfig.isRadioactiveDrivesEnabled()) {
            for (DeferredItem<RadioactiveDriveItem> item : RADIOACTIVE_BY_TIER.values()) {
                stacks.add(new ItemStack(item.get()));
            }
        } else if (!extrasEnabled) {
            for (Map.Entry<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> entry : RADIOACTIVE_BY_TIER.entrySet()) {
                if (isExtrasTier(entry.getKey())) {
                    stacks.add(new ItemStack(entry.getValue().get()));
                }
            }
        }
        return stacks;
    }

    public static boolean isDriveDisabled(net.minecraft.world.item.Item item) {
        boolean extrasEnabled = QIODrivesConfig.isExtrasDrivesEnabled();
        if (!QIODrivesConfig.isFluidDrivesEnabled() || !extrasEnabled) {
            for (Map.Entry<FluidDriveTier, DeferredItem<FluidDriveItem>> entry : BY_TIER.entrySet()) {
                if (item == entry.getValue().get()
                        && (!QIODrivesConfig.isFluidDrivesEnabled() || isExtrasTier(entry.getKey()))) {
                    return true;
                }
            }
        }
        if (!QIODrivesConfig.isChemicalDrivesEnabled() || !extrasEnabled) {
            for (Map.Entry<ChemicalDriveTier, DeferredItem<ChemicalDriveItem>> entry : CHEMICAL_BY_TIER.entrySet()) {
                if (item == entry.getValue().get()
                        && (!QIODrivesConfig.isChemicalDrivesEnabled() || isExtrasTier(entry.getKey()))) {
                    return true;
                }
            }
        }
        if (!QIODrivesConfig.isRadioactiveDrivesEnabled() || !extrasEnabled) {
            for (Map.Entry<ChemicalDriveTier, DeferredItem<RadioactiveDriveItem>> entry : RADIOACTIVE_BY_TIER.entrySet()) {
                if (item == entry.getValue().get()
                        && (!QIODrivesConfig.isRadioactiveDrivesEnabled() || isExtrasTier(entry.getKey()))) {
                    return true;
                }
            }
        }
        return false;
    }
}
