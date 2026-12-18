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

/** A chemical-storing QIO drive accepted by Mekanism's QIO Drive Array slots. */
public class ChemicalDriveItem extends Item implements IQIODriveItem {
    private final ChemicalDriveTier tier;

    public ChemicalDriveItem(ChemicalDriveTier tier, Properties properties) {
        super(properties.stacksTo(1)
                .component(ModDataComponents.CHEMICAL_CONTENTS.get(), ChemicalDriveContents.EMPTY));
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

    public ChemicalDriveContents getContents(ItemStack stack) {
        if (stack.has(ModDataComponents.LEGACY_CHEMICAL_CONTENTS.get())) {
            List<StoredChemical> legacy = stack.getOrDefault(ModDataComponents.LEGACY_CHEMICAL_CONTENTS.get(), List.of());
            if (QIOContentTypeLookup.canRegisterOnCurrentThread()) {
                ChemicalDriveContents migrated = legacy.isEmpty() ? ChemicalDriveContents.EMPTY : new ChemicalDriveContents(legacy);
                stack.set(ModDataComponents.CHEMICAL_CONTENTS.get(), migrated);
                stack.remove(ModDataComponents.LEGACY_CHEMICAL_CONTENTS.get());
                return migrated;
            }
            return legacy.isEmpty() ? ChemicalDriveContents.EMPTY : ChemicalDriveContents.legacy(legacy);
        }
        return stack.getOrDefault(ModDataComponents.CHEMICAL_CONTENTS.get(), ChemicalDriveContents.EMPTY);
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
        ChemicalDriveContents contents = getContents(stack);
        tooltip.add(ModLang.CHEMICAL_STORED_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                TextUtils.format(contents.totalAmount()), TextUtils.format(tier.getCapacityMb())));
        tooltip.add(ModLang.FLUID_TYPES_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                TextUtils.format(contents.typeCount()), TextUtils.format(tier.getTypeCapacity())));
    }
}
