package dev.qiofluiddrive.storage;

import dev.qiofluiddrive.ModLang;
import dev.qiofluiddrive.registry.ModDataComponents;
import java.util.List;
import mekanism.api.text.EnumColor;
import mekanism.api.text.TextComponentUtil;
import mekanism.common.content.qio.IQIODriveItem;
import mekanism.common.util.text.TextUtils;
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
        if (stack.has(ModDataComponents.LEGACY_FLUID_CONTENTS.get())) {
            List<StoredFluid> legacy = stack.getOrDefault(ModDataComponents.LEGACY_FLUID_CONTENTS.get(), List.of());
            if (QIOContentTypeLookup.canRegisterOnCurrentThread()) {
                FluidDriveContents migrated = legacy.isEmpty() ? FluidDriveContents.EMPTY : new FluidDriveContents(legacy);
                stack.set(ModDataComponents.FLUID_CONTENTS.get(), migrated);
                stack.remove(ModDataComponents.LEGACY_FLUID_CONTENTS.get());
                return migrated;
            }
            return legacy.isEmpty() ? FluidDriveContents.EMPTY : FluidDriveContents.legacy(legacy);
        }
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
        tooltip.add(ModLang.FLUID_STORED_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                TextUtils.format(contents.totalAmount()), TextUtils.format(tier.getCapacityMb())));
        tooltip.add(ModLang.FLUID_TYPES_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                TextUtils.format(contents.typeCount()), TextUtils.format(tier.getTypeCapacity())));
    }
}
