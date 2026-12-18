package dev.qiofluiddrive.client;

import java.util.UUID;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.lib.inventory.HashedItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * A read-only fluid entry shown directly inside Mekanism's QIO item viewer
 * grid. It deliberately has no backing item UUID: taking fluids out through the
 * dashboard grid is disabled, while the icon/count/tooltip render like stored
 * items.
 */
public final class FluidScrollableSlot implements IScrollableSlot {
    private static final UUID NIL_UUID = new UUID(0L, 0L);
    private static final HashedItem DISPLAY_ANCHOR = HashedItem.raw(new ItemStack(Items.BUCKET));

    private final FluidStack fluid;
    private final long amount;

    public FluidScrollableSlot(FluidStack fluid, long amount) {
        this.fluid = new FluidStack(fluid.getFluidHolder(), 1, fluid.getComponentsPatch());
        this.amount = Math.max(0L, amount);
    }

    public FluidStack fluid() {
        return fluid;
    }

    @Override
    public HashedItem item() {
        return DISPLAY_ANCHOR;
    }

    @Override
    public UUID itemUUID() {
        return NIL_UUID;
    }

    @Override
    public long count() {
        return amount;
    }

    @Override
    public String getDisplayName() {
        return fluid.getHoverName().getString();
    }

    @Override
    public String getModID() {
        return BuiltInRegistries.FLUID.getKey(fluid.getFluid()).getNamespace();
    }

    @Override
    public ResourceLocation getRegistryName() {
        return BuiltInRegistries.FLUID.getKey(fluid.getFluid());
    }

    @Override
    public ItemStack getInternalStack() {
        return ItemStack.EMPTY;
    }
}
