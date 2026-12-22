package dev.qiodrive.registry;

import dev.qiodrive.QIODrive;
import dev.qiodrive.upgrade.FluidDriveUpgradeRecipeSerializer;
import dev.qiodrive.upgrade.ChemicalDriveUpgradeRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    private ModRecipes() {
    }

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, QIODrive.NAMESPACE);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> FLUID_DRIVE_UPGRADE =
            SERIALIZERS.register("fluid_drive_upgrade", FluidDriveUpgradeRecipeSerializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> CHEMICAL_DRIVE_UPGRADE =
            SERIALIZERS.register("chemical_drive_upgrade", ChemicalDriveUpgradeRecipeSerializer::new);
}
