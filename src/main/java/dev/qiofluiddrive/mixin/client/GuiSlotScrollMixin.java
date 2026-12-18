package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.ModLang;
import dev.qiofluiddrive.client.ChemicalScrollableSlot;
import dev.qiofluiddrive.client.ClientChemicalIcons;
import dev.qiofluiddrive.client.ClientFluidIcons;
import dev.qiofluiddrive.client.FluidQuantityFormat;
import dev.qiofluiddrive.client.FluidScrollableSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.scroll.GuiSlotScroll;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws virtual fluid and chemical entries in Mekanism's QIO grid. */
@Mixin(value = GuiSlotScroll.class, remap = false)
public abstract class GuiSlotScrollMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void qioDrives$renderCustomSlot(GuiGraphics graphics, IScrollableSlot slot, int slotX, int slotY, CallbackInfo ci) {
        GuiElement self = (GuiElement) (Object) this;
        int x = self.getRelativeX() + slotX + 1;
        int y = self.getRelativeY() + slotY + 1;
        long count;
        if (slot instanceof FluidScrollableSlot fluidSlot) {
            ClientFluidIcons.drawFluidIcon(graphics, x, y, fluidSlot.fluid());
            count = fluidSlot.count();
        } else if (slot instanceof ChemicalScrollableSlot chemicalSlot) {
            ClientChemicalIcons.drawChemicalIcon(graphics, x, y, chemicalSlot.chemicalStack());
            count = chemicalSlot.count();
        } else {
            return;
        }
        ci.cancel();
        qioDrives$drawSlotCount(graphics, x, y, count);
    }

    private static void qioDrives$drawSlotCount(GuiGraphics graphics, int x, int y, long count) {
        if (count > 1) {
            Component text = Component.literal(FluidQuantityFormat.format(count));
            Font font = Minecraft.getInstance().font;
            float scale = 0.6F;
            if (font.width(text) * scale >= 16.0F) {
                scale = 0.5F;
            }
            float scaledWidth = font.width(text) * scale;
            float halfLineHeight = font.lineHeight / 2.0F;
            float yAdd = halfLineHeight - halfLineHeight * scale;
            var pose = graphics.pose();
            pose.pushPose();
            // Same right/bottom aligned region and scale-origin correction as Mekanism's renderSlotText.
            pose.translate(x + 16 - scaledWidth, y + 9 + yAdd, 200);
            pose.scale(scale, scale, 1.0F);
            graphics.drawString(font, text, 0, 0, 0xFFFFFF, true);
            pose.popPose();
        }
    }

    @Inject(method = "renderSlotTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void qioDrives$renderCustomTooltip(GuiGraphics graphics, IScrollableSlot slot, int mouseX, int mouseY, CallbackInfo ci) {
        List<Component> lines = new ArrayList<>(3);
        if (slot instanceof ChemicalScrollableSlot chemicalSlot) {
            ChemicalStack identity = chemicalSlot.chemicalStack();
            ResourceLocation key = MekanismAPI.CHEMICAL_REGISTRY.getKey(identity.getChemical());
            String namespace = key == null ? "mekanism" : key.getNamespace();
            String modName = ModList.get().getModContainerById(namespace)
                    .map(container -> container.getModInfo().getDisplayName())
                    .orElseGet(() -> titleCaseNamespace(namespace));
            lines.add(identity.getTextComponent().copy().withStyle(ChatFormatting.WHITE));
            lines.add(Component.literal(modName).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
            if (FluidQuantityFormat.isCompact(chemicalSlot.count())) {
                lines.add(ModLang.FLUID_STORED_COUNT.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                        FluidQuantityFormat.exactBuckets(chemicalSlot.count())));
            }
            graphics.renderTooltip(Minecraft.getInstance().font, lines, Optional.empty(), ItemStack.EMPTY, mouseX, mouseY);
            ci.cancel();
            return;
        }
        if (!(slot instanceof FluidScrollableSlot fluidSlot)) {
            return;
        }
        FluidStack fluid = fluidSlot.fluid();
        String namespace = BuiltInRegistries.FLUID.getKey(fluid.getFluid()).getNamespace();
        String modName = ModList.get().getModContainerById(namespace)
                .map(container -> container.getModInfo().getDisplayName())
                .orElseGet(() -> titleCaseNamespace(namespace));
        lines.add(fluid.getHoverName().copy().withStyle(ChatFormatting.WHITE));
        lines.add(Component.literal(modName).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
        if (FluidQuantityFormat.isCompact(fluidSlot.count())) {
            // Match Mekanism's extra "Stored count" line for large item stacks, but express
            // the exact fluid volume in buckets with decimals for fractional buckets.
            lines.add(ModLang.FLUID_STORED_COUNT.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                    FluidQuantityFormat.exactBuckets(fluidSlot.count())));
        }
        graphics.renderTooltip(Minecraft.getInstance().font, lines, Optional.empty(), ItemStack.EMPTY, mouseX, mouseY);
        ci.cancel();
    }

    private static String titleCaseNamespace(String namespace) {
        String spaced = namespace.replace('_', ' ').replace('-', ' ');
        return spaced.isEmpty() ? spaced : Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }
}
