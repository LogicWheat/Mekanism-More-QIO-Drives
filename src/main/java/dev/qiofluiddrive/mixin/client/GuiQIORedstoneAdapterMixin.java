package dev.qiofluiddrive.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.qiofluiddrive.client.ClientChemicalIcons;
import dev.qiofluiddrive.client.ClientFluidIcons;
import dev.qiofluiddrive.redstone.RedstoneAdapterFilterDisplay;
import dev.qiofluiddrive.storage.FluidKey;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.gui.qio.GuiQIORedstoneAdapter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Draws the actual fluid/chemical sprite instead of the synthetic paper carrier in the adapter filter slot. */
@Mixin(value = GuiQIORedstoneAdapter.class, remap = false)
public abstract class GuiQIORedstoneAdapterMixin {
    @WrapOperation(
            method = "drawForegroundText",
            at = @At(
                    value = "INVOKE",
                    target = "Lmekanism/client/gui/qio/GuiQIORedstoneAdapter;renderItem(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;II)V"
            ),
            remap = false
    )
    private void qioDrives$renderFilterTarget(GuiQIORedstoneAdapter gui, GuiGraphics graphics, ItemStack stack, int x, int y,
            Operation<Void> original) {
        FluidKey fluidKey = RedstoneAdapterFilterDisplay.fluidKey(stack);
        if (fluidKey != null) {
            // Native renderItem draws a 16x16 item directly at (x, y), inside the slot at (x-1, y-1).
            ClientFluidIcons.drawFluidIcon(graphics, x, y, fluidKey.createStack());
            return;
        }
        Holder<Chemical> chemical = RedstoneAdapterFilterDisplay.chemicalKey(stack);
        if (chemical != null) {
            ClientChemicalIcons.drawChemicalIcon(graphics, x, y, new ChemicalStack(chemical, 1));
            return;
        }
        original.call(gui, graphics, stack, x, y);
    }
}
