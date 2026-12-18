package dev.qiofluiddrive.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public final class FluidDriveUpgradeRecipeSerializer implements RecipeSerializer<FluidDriveUpgradeRecipe> {

    public static final MapCodec<FluidDriveUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(FluidDriveUpgradeRecipe::getGroup),
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(FluidDriveUpgradeRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStack.CODEC.fieldOf("result").forGetter(FluidDriveUpgradeRecipe::resultStack),
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(FluidDriveUpgradeRecipe::showNotification)
    ).apply(instance, FluidDriveUpgradeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidDriveUpgradeRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, FluidDriveUpgradeRecipe::getGroup,
                    CraftingBookCategory.STREAM_CODEC, FluidDriveUpgradeRecipe::category,
                    ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
                    ItemStack.STREAM_CODEC, FluidDriveUpgradeRecipe::resultStack,
                    ByteBufCodecs.BOOL, FluidDriveUpgradeRecipe::showNotification,
                    FluidDriveUpgradeRecipe::new);

    @Override
    public MapCodec<FluidDriveUpgradeRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, FluidDriveUpgradeRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
