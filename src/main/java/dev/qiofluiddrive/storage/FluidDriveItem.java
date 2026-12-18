package dev.qiofluiddrive.storage;

import dev.qiofluiddrive.registry.ModDataComponents;
import java.util.List;
import mekanism.api.text.TextComponentUtil;
import mekanism.common.content.qio.IQIODriveItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

/**
 * A fluid-storing QIO drive. It implements {@link IQIODriveItem} so Mekanism's
 * drive slots accept it; its Mekanism item capacities are zero because all
 * capacity is managed by our fluid subsystem, not by Mekanism's item map.
 */
public class FluidDriveItem extends Item implements IQIODriveItem {
    private final FluidDriveTier tier;

    public FluidDriveItem(FluidDriveTier tier, Properties properties) {
        super(properties.stacksTo(1)
                .component(ModDataComponents.FLUID_CONTENTS.get(), FluidDriveContents.EMPTY));
        this.tier = tier;
    }

    public FluidDriveTier getFluidTier() {
        return tier;
    }

    @Override
    public long getCountCapacity(ItemStack stack) {
        return 0;
    }

    @Override
    public int getTypeCapacity(ItemStack stack) {
        return 0;
    }

    public FluidDriveContents getContents(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID_CONTENTS.get(), FluidDriveContents.EMPTY);
    }

    public long getStoredAmount(ItemStack stack) {
        return getContents(stack).totalAmount();
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return TextComponentUtil.build(TextColor.fromRgb(tier.getColorRgb()), super.getName(stack));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
            @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        FluidDriveContents contents = getContents(stack);
        tooltip.add(Component.translatable("tooltip.qio-fluid-drive.stored",
                Component.literal(String.format("%,d", contents.totalAmount())).withStyle(ChatFormatting.AQUA),
                Component.literal(String.format("%,d", tier.getCapacityMb())).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.qio-fluid-drive.types",
                Component.literal(String.format("%,d", contents.typeCount())).withStyle(ChatFormatting.AQUA),
                Component.literal(String.format("%,d", tier.getTypeCapacity())).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));
    }
}
