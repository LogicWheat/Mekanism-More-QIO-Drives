package dev.qiofluiddrive.storage;

import dev.qiofluiddrive.ModLang;
import dev.qiofluiddrive.config.QIODrivesConfig;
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

/** Radioactive-material-only QIO drive with 1/16 capacity and type limit of the same-tier chemical drive. */
public class RadioactiveDriveItem extends Item implements IQIODriveItem, ChemicalDriveAccess {
    private final ChemicalDriveTier tier;

    public RadioactiveDriveItem(ChemicalDriveTier tier, Properties properties) {
        // Empty drives intentionally have no explicit content component on their default stack.
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public ChemicalDriveTier getChemicalTier() {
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

    @Override
    public long getCapacityMb() {
        return QIODrivesConfig.radioactiveCapacityMb(tier);
    }

    @Override
    public int getTypeCapacity() {
        return QIODrivesConfig.radioactiveTypeLimit(tier);
    }

    @Override
    public boolean isRadioactiveOnly() {
        return true;
    }

    @Override
    public ChemicalDriveContents getContents(ItemStack stack) {
        ChemicalDriveContents contents = stack.getOrDefault(ModDataComponents.CHEMICAL_CONTENTS.get(), ChemicalDriveContents.EMPTY);
        ChemicalDriveContents sanitized = contents.withoutDisallowed(true);
        if (sanitized != contents) {
            stack.set(ModDataComponents.CHEMICAL_CONTENTS.get(), sanitized);
        }
        return sanitized;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return TextComponentUtil.build(TextColor.fromRgb(tier.getColorRgb()), super.getName(stack));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
            @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        ChemicalDriveContents contents = getContents(stack);
        tooltip.add(ModLang.RADIOACTIVE_STORED_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                TextUtils.format(contents.totalAmount()), TextUtils.format(getCapacityMb())));
        tooltip.add(ModLang.FLUID_TYPES_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                TextUtils.format(contents.typeCount()), TextUtils.format(getTypeCapacity())));
    }
}
