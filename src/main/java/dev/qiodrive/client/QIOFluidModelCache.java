package dev.qiodrive.client;

import dev.qiodrive.QIODrive;
import mekanism.client.model.BaseModelCache;
import mekanism.client.model.BaseModelCache.JSONModelData;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Registers base-family and Mekanism Extras-tier QIO drive casing models with Mekanism's JSON model pipeline. */
public final class QIOFluidModelCache extends BaseModelCache {
    private static final String[] EXTRAS_TIER_NAMES = {"collapse", "gamma", "black_hole", "singularity"};
    public static final QIOFluidModelCache INSTANCE = new QIOFluidModelCache();

    public final JSONModelData[] COPPER_DRIVES = new JSONModelData[DriveStatus.values().length];
    public final JSONModelData[] OSMIUM_DRIVES = new JSONModelData[DriveStatus.values().length];
    public final JSONModelData[] RADIOACTIVE_DRIVES = new JSONModelData[DriveStatus.values().length];
    /** Four Mekanism Extras tiers (collapse, gamma, black_hole, singularity), indexed by tier then status. */
    public final JSONModelData[][] FLUID_EXTRAS_DRIVES = new JSONModelData[4][DriveStatus.values().length];
    public final JSONModelData[][] CHEMICAL_EXTRAS_DRIVES = new JSONModelData[4][DriveStatus.values().length];
    public final JSONModelData[][] RADIOACTIVE_EXTRAS_DRIVES = new JSONModelData[4][DriveStatus.values().length];
    private QIOFluidModelCache() {
        super(QIODrive.NAMESPACE);
        COPPER_DRIVES[DriveStatus.OFFLINE.ordinal()] = registerJSON("block/qio_drive/copper_offline");
        COPPER_DRIVES[DriveStatus.READY.ordinal()] = registerJSON("block/qio_drive/copper_empty");
        COPPER_DRIVES[DriveStatus.NEAR_FULL.ordinal()] = registerJSON("block/qio_drive/copper_partial");
        COPPER_DRIVES[DriveStatus.FULL.ordinal()] = registerJSON("block/qio_drive/copper_full");
        OSMIUM_DRIVES[DriveStatus.OFFLINE.ordinal()] = registerJSON("block/qio_drive/osmium_offline");
        OSMIUM_DRIVES[DriveStatus.READY.ordinal()] = registerJSON("block/qio_drive/osmium_empty");
        OSMIUM_DRIVES[DriveStatus.NEAR_FULL.ordinal()] = registerJSON("block/qio_drive/osmium_partial");
        OSMIUM_DRIVES[DriveStatus.FULL.ordinal()] = registerJSON("block/qio_drive/osmium_full");
        RADIOACTIVE_DRIVES[DriveStatus.OFFLINE.ordinal()] = registerJSON("block/qio_drive/radioactive_offline");
        RADIOACTIVE_DRIVES[DriveStatus.READY.ordinal()] = registerJSON("block/qio_drive/radioactive_empty");
        RADIOACTIVE_DRIVES[DriveStatus.NEAR_FULL.ordinal()] = registerJSON("block/qio_drive/radioactive_partial");
        RADIOACTIVE_DRIVES[DriveStatus.FULL.ordinal()] = registerJSON("block/qio_drive/radioactive_full");
        for (int tier = 0; tier < EXTRAS_TIER_NAMES.length; tier++) {
            String name = EXTRAS_TIER_NAMES[tier];
            registerExtrasTier(FLUID_EXTRAS_DRIVES[tier], "fluid_" + name);
            registerExtrasTier(CHEMICAL_EXTRAS_DRIVES[tier], "chemical_" + name);
            registerExtrasTier(RADIOACTIVE_EXTRAS_DRIVES[tier], "radioactive_" + name);
        }
    }

    private void registerExtrasTier(JSONModelData[] models, String prefix) {
        models[DriveStatus.OFFLINE.ordinal()] = registerJSON("block/qio_drive/" + prefix + "_offline");
        models[DriveStatus.READY.ordinal()] = registerJSON("block/qio_drive/" + prefix + "_empty");
        models[DriveStatus.NEAR_FULL.ordinal()] = registerJSON("block/qio_drive/" + prefix + "_partial");
        models[DriveStatus.FULL.ordinal()] = registerJSON("block/qio_drive/" + prefix + "_full");
    }

    public void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        setup(event);
    }

    public void onBakingCompleted(ModelEvent.BakingCompleted event) {
        onBake(event);
    }
}
