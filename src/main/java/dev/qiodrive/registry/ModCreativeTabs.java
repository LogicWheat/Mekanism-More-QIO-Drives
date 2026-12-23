package dev.qiodrive.registry;

import dev.qiodrive.QIODrive;
import dev.qiodrive.config.QIODrivesConfig;
import dev.qiodrive.storage.ChemicalDriveItem;
import dev.qiodrive.storage.FluidDriveTier;
import dev.qiodrive.storage.ChemicalDriveTier;
import dev.qiodrive.storage.FluidDriveItem;
import dev.qiodrive.storage.RadioactiveDriveItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, QIODrive.NAMESPACE);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.qio_drives.main"))
                    .icon(() -> new ItemStack(ModItems.SUPERMASSIVE_QIO_FLUID_DRIVE.get()))
                    .displayItems((params, output) -> {
                        if (QIODrivesConfig.isFluidDrivesEnabled()) {
                            for (FluidDriveTier tier : FluidDriveTier.values()) {
                                if (ModItems.isExtrasTier(tier) && !QIODrivesConfig.isExtrasDrivesEnabled()) {
                                    continue;
                                }
                                DeferredItem<FluidDriveItem> item = ModItems.get(tier);
                                if (item != null) {
                                    output.accept(item.get());
                                }
                            }
                        }
                        if (QIODrivesConfig.isChemicalDrivesEnabled()) {
                            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                                if (ModItems.isExtrasTier(tier) && !QIODrivesConfig.isExtrasDrivesEnabled()) {
                                    continue;
                                }
                                DeferredItem<ChemicalDriveItem> item = ModItems.getChemical(tier);
                                if (item != null) {
                                    output.accept(item.get());
                                }
                            }
                        }
                        if (QIODrivesConfig.isRadioactiveDrivesEnabled()) {
                            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                                if (ModItems.isExtrasTier(tier) && !QIODrivesConfig.isExtrasDrivesEnabled()) {
                                    continue;
                                }
                                DeferredItem<RadioactiveDriveItem> item = ModItems.getRadioactive(tier);
                                if (item != null) {
                                    output.accept(item.get());
                                }
                            }
                        }
                    })
                    .build());
}
