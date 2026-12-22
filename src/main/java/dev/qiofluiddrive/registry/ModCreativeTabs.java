package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.config.QIODrivesConfig;
import dev.qiofluiddrive.storage.FluidDriveTier;
import dev.qiofluiddrive.storage.ChemicalDriveTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, QIOFluidDrive.NAMESPACE);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.qio_drives.main"))
                    .icon(() -> new ItemStack(ModItems.SUPERMASSIVE_QIO_FLUID_DRIVE.get()))
                    .displayItems((params, output) -> {
                        if (QIODrivesConfig.isFluidDrivesEnabled()) {
                            for (FluidDriveTier tier : FluidDriveTier.values()) {
                                output.accept(ModItems.get(tier).get());
                            }
                        }
                        if (QIODrivesConfig.isChemicalDrivesEnabled()) {
                            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                                output.accept(ModItems.getChemical(tier).get());
                            }
                        }
                        if (QIODrivesConfig.isRadioactiveDrivesEnabled()) {
                            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                                output.accept(ModItems.getRadioactive(tier).get());
                            }
                        }
                    })
                    .build());
}
