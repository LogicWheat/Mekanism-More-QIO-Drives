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

public final class ChemicalDriveUpgradeRecipeSerializer implements RecipeSerializer<ChemicalDriveUpgradeRecipe> {
    public static final MapCodec<ChemicalDriveUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(ChemicalDriveUpgradeRecipe::getGroup),
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(ChemicalDriveUpgradeRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStack.CODEC.fieldOf("result").forGetter(ChemicalDriveUpgradeRecipe::resultStack),
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ChemicalDriveUpgradeRecipe::showNotification)
    ).apply(instance, ChemicalDriveUpgradeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalDriveUpgradeRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, ChemicalDriveUpgradeRecipe::getGroup,
                    CraftingBookCategory.STREAM_CODEC, ChemicalDriveUpgradeRecipe::category,
                    ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
                    ItemStack.STREAM_CODEC, ChemicalDriveUpgradeRecipe::resultStack,
                    ByteBufCodecs.BOOL, ChemicalDriveUpgradeRecipe::showNotification,
                    ChemicalDriveUpgradeRecipe::new);

    @Override
    public MapCodec<ChemicalDriveUpgradeRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ChemicalDriveUpgradeRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
