package dev.qiofluiddrive.registry;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.upgrade.FluidDriveUpgradeRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    private ModRecipes() {
    }

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, QIOFluidDrive.NAMESPACE);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> FLUID_DRIVE_UPGRADE =
            SERIALIZERS.register("fluid_drive_upgrade", FluidDriveUpgradeRecipeSerializer::new);
}
