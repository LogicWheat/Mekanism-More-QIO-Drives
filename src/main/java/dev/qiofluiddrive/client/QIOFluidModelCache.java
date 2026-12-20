package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import mekanism.client.model.BaseModelCache;
import mekanism.client.model.BaseModelCache.JSONModelData;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Registers the four copper drive casing models with Mekanism's JSON model pipeline. */
public final class QIOFluidModelCache extends BaseModelCache {
    public static final QIOFluidModelCache INSTANCE = new QIOFluidModelCache();

    public final JSONModelData[] COPPER_DRIVES = new JSONModelData[DriveStatus.values().length];
    public final JSONModelData[] OSMIUM_DRIVES = new JSONModelData[DriveStatus.values().length];
    public final JSONModelData[] RADIOACTIVE_DRIVES = new JSONModelData[DriveStatus.values().length];

    private QIOFluidModelCache() {
        super(QIOFluidDrive.NAMESPACE);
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
    }

    public void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        setup(event);
    }

    public void onBakingCompleted(ModelEvent.BakingCompleted event) {
        onBake(event);
    }
}
