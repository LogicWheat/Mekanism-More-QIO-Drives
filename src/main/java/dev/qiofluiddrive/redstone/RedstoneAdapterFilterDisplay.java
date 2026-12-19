package dev.qiofluiddrive.redstone;

import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.storage.FluidKey;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Synthetic paper stacks used as the redstone adapter's filter target for
 * fluids and chemicals. They travel through Mekanism's existing item target
 * sync, sustained NBT and block-pick component paths unchanged.
 */
public final class RedstoneAdapterFilterDisplay {
    private RedstoneAdapterFilterDisplay() {
    }

    public static ItemStack forFluid(FluidKey key) {
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(ModDataComponents.FLUID_TYPE_KEY.get(), key);
        stack.set(DataComponents.CUSTOM_NAME, key.createStack().getHoverName().copy());
        return stack;
    }

    public static ItemStack forChemical(Holder<Chemical> chemical) {
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(ModDataComponents.CHEMICAL_TYPE_KEY.get(), chemical);
        stack.set(DataComponents.CUSTOM_NAME, new ChemicalStack(chemical, 1).getTextComponent().copy());
        return stack;
    }

    @Nullable
    public static FluidKey fluidKey(ItemStack stack) {
        return stack.isEmpty() ? null : stack.get(ModDataComponents.FLUID_TYPE_KEY.get());
    }

    @Nullable
    public static Holder<Chemical> chemicalKey(ItemStack stack) {
        return stack.isEmpty() ? null : stack.get(ModDataComponents.CHEMICAL_TYPE_KEY.get());
    }
}
