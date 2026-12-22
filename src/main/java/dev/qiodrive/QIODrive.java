package dev.qiodrive;

import dev.qiodrive.network.ModNetwork;
import dev.qiodrive.config.QIODrivesConfig;
import dev.qiodrive.registry.ModConditions;
import dev.qiodrive.registry.ModCreativeTabs;
import dev.qiodrive.registry.ModDataComponents;
import dev.qiodrive.registry.ModItems;
import dev.qiodrive.registry.ModRecipes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Mekanism: More QIO Drives: fluid, chemical, and radioactive material storage for Mekanism's Quantum Item Orchestration system.
 */
@Mod(QIODrive.MOD_ID)
public final class QIODrive {
    /** Loader mod id. NeoForge only permits lower-case letters, digits and underscores here. */
    public static final String MOD_ID = "qio_drives";
    /** Registry/resource namespace aligned with the loader id so mod-name tooltips resolve to the display name. */
    public static final String NAMESPACE = MOD_ID;

    public QIODrive(IEventBus modEventBus, ModContainer modContainer) {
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
