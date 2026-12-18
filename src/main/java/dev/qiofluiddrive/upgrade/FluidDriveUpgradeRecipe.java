package dev.qiofluiddrive.upgrade;

import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.registry.ModRecipes;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.FluidDriveItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * A normal shaped recipe for fluid drives whose result inherits the exact fluid
 * component of the lower-tier drive used as an ingredient. Vanilla's result
 * copy alone would drop the contents; Mekanism's {@code mek_data} serializer
 * only knows Mekanism's own data types, so fluid drives need this serializer.
 */
public class FluidDriveUpgradeRecipe extends ShapedRecipe {
    private final ItemStack resultStack;
    private final boolean showNotification;

    public FluidDriveUpgradeRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
            ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.resultStack = result;
        this.showNotification = showNotification;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FLUID_DRIVE_UPGRADE.get();
    }

    @Override
    public boolean showNotification() {
        return showNotification;
    }

    public ItemStack resultStack() {
        return resultStack;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        if (result.isEmpty()) {
            return result;
        }
        FluidDriveContents carried = FluidDriveContents.EMPTY;
        boolean foundDrive = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack ingredient = input.getItem(i);
            if (ingredient.getItem() instanceof FluidDriveItem drive) {
                if (foundDrive) {
                    // More than one drive in an upgrade grid is ambiguous; never duplicate contents.
                    return ItemStack.EMPTY;
                }
                foundDrive = true;
                carried = drive.getContents(ingredient);
            }
        }
        result.set(ModDataComponents.FLUID_CONTENTS.get(), carried);
        return result;
    }
}
