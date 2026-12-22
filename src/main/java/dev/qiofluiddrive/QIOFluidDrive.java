package dev.qiofluiddrive;

import dev.qiofluiddrive.network.ModNetwork;
import dev.qiofluiddrive.config.QIODrivesConfig;
import dev.qiofluiddrive.registry.ModConditions;
import dev.qiofluiddrive.registry.ModCreativeTabs;
import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.registry.ModItems;
import dev.qiofluiddrive.registry.ModRecipes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * QIO Fluid Drive: fluid storage for Mekanism's Quantum Item Orchestration system.
 */
@Mod(QIOFluidDrive.MOD_ID)
public final class QIOFluidDrive {
    /** Loader mod id. NeoForge only permits lower-case letters, digits and underscores here. */
    public static final String MOD_ID = "qio_drives";
    /** Registry/resource namespace aligned with the loader id so mod-name tooltips resolve to the display name. */
    public static final String NAMESPACE = MOD_ID;

    public QIOFluidDrive(IEventBus modEventBus, ModContainer modContainer) {
        QIODrivesConfig.register(modContainer);
        modEventBus.addListener(QIODrivesConfig::onLoading);
        modEventBus.addListener(QIODrivesConfig::onReloading);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModConditions.CONDITION_CODECS.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        modEventBus.addListener(ModNetwork::register);
    }
}
