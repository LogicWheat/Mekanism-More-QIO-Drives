package dev.qiofluiddrive.qio;

import net.neoforged.neoforge.client.model.data.ModelProperty;

/** Model-data keys shared by the drive array block entity and its client model. */
public final class FluidDriveModelProperties {
    private FluidDriveModelProperties() {
    }

    /** 12-byte mask; non-zero means the matching array slot holds a fluid drive. */
    public static final ModelProperty<byte[]> FLUID_DRIVE_MASK = new ModelProperty<>();
    /**
     * Fullness bytes for masked slots. Native Mekanism quads receive a status
     * array with masked slots zeroed so they never draw a grey drive over ours.
     */
    public static final ModelProperty<byte[]> FLUID_DRIVE_STATUS = new ModelProperty<>();
    /** 12-byte mask; non-zero means the matching array slot holds a chemical drive. */
    public static final ModelProperty<byte[]> CHEMICAL_DRIVE_MASK = new ModelProperty<>();
    /** Fullness bytes for osmium-cased chemical drive slots. */
    public static final ModelProperty<byte[]> CHEMICAL_DRIVE_STATUS = new ModelProperty<>();
    /** 12-byte mask; non-zero means the matching array slot holds a radioactive-material drive. */
    public static final ModelProperty<byte[]> RADIOACTIVE_DRIVE_MASK = new ModelProperty<>();
    /** Fullness bytes for osmium/lead radioactive casing slots. */
    public static final ModelProperty<byte[]> RADIOACTIVE_DRIVE_STATUS = new ModelProperty<>();
}
