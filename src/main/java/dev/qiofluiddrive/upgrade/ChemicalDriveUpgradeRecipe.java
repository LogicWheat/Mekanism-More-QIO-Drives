package dev.qiofluiddrive.upgrade;

import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.registry.ModRecipes;
import dev.qiofluiddrive.storage.ChemicalDriveContents;
import dev.qiofluiddrive.storage.ChemicalDriveAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/** Shaped chemical-drive upgrade that carries the full chemical component to the next tier. */
public class ChemicalDriveUpgradeRecipe extends ShapedRecipe {
    private final ItemStack resultStack;
    private final boolean showNotification;

    public ChemicalDriveUpgradeRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
            ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.resultStack = result;
        this.showNotification = showNotification;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CHEMICAL_DRIVE_UPGRADE.get();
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
        ChemicalDriveContents carried = ChemicalDriveContents.EMPTY;
        boolean foundDrive = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack ingredient = input.getItem(i);
            if (ingredient.getItem() instanceof ChemicalDriveAccess drive) {
                if (foundDrive) {
                    return ItemStack.EMPTY;
                }
                foundDrive = true;
                carried = drive.getContents(ingredient);
            }
        }
        result.set(ModDataComponents.CHEMICAL_CONTENTS.get(), carried);
        return result;
    }
}
