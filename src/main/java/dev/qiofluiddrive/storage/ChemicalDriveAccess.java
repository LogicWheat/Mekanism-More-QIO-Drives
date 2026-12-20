package dev.qiofluiddrive.storage;

import net.minecraft.world.item.ItemStack;

/** Common contract for ordinary and radioactive-only chemical drives. */
public interface ChemicalDriveAccess {
    long getCapacityMb();

    int getTypeCapacity();

    boolean isRadioactiveOnly();

    ChemicalDriveContents getContents(ItemStack stack);

    default long getStoredAmount(ItemStack stack) {
        return getContents(stack).totalAmount();
    }
}
