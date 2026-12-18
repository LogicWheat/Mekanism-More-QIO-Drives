package dev.qiofluiddrive.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Client helpers for dropper / chemical-tank hints. */
public final class ClientChemicalRendering {
    private ClientChemicalRendering() {
    }

    public static ChemicalStack containedChemical(ItemStack stack) {
        if (stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        IChemicalHandler handler = Capabilities.CHEMICAL.getCapability(stack);
        if (handler == null) {
            return ChemicalStack.EMPTY;
        }
        for (int tank = 0; tank < handler.getChemicalTanks(); tank++) {
            ChemicalStack chemical = handler.getChemicalInTank(tank);
            if (!chemical.isEmpty()) {
                return chemical.copy();
            }
        }
        return ChemicalStack.EMPTY;
    }

    public static boolean hasChemicalContainer(ItemStack stack) {
        return !stack.isEmpty() && Capabilities.CHEMICAL.getCapability(stack) != null;
    }

    public static void renderDashboardHint(GuiGraphics graphics, int mouseX, int mouseY, ChemicalStack chemical) {
        if (chemical.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        List<Component> lines = new ArrayList<>(4);
        lines.add(Component.translatable("tooltip.qio_drives.hint.chemical",
                chemical.getTextComponent().copy().withStyle(ChatFormatting.GOLD)));
        lines.add(Component.translatable("tooltip.qio_drives.hint.amount",
                Component.literal(String.format("%,d mB", chemical.getAmount())).withStyle(ChatFormatting.AQUA)));
        lines.add(Component.translatable("tooltip.qio_drives.hint.chemical.left_click").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.qio_drives.hint.chemical.right_click").withStyle(ChatFormatting.GRAY));
        int textWidth = 0;
        for (Component line : lines) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        int width = textWidth + 12;
        int height = lines.size() * font.lineHeight + 8;
        int maxX = minecraft.getWindow().getGuiScaledWidth() - 4;
        int maxY = minecraft.getWindow().getGuiScaledHeight() - 4;
        int x = mouseX - 18 - width;
        x = Math.max(4, Math.min(x, maxX - width));
        int y = mouseY - 8;
        y = Math.max(4, Math.min(y, maxY - height));
        graphics.renderTooltip(font, lines, Optional.empty(), ItemStack.EMPTY, x, y);
    }

    /** Filter-editor hint rendered from inside a translated Mekanism GuiWindow pose. */
    public static void renderFilterHintRelative(GuiGraphics graphics, int relativeMouseX, int relativeMouseY,
            int guiLeft, int guiTop, ChemicalStack chemical) {
        if (chemical.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        List<Component> lines = new ArrayList<>(3);
        lines.add(Component.translatable("tooltip.qio_drives.hint.chemical",
                chemical.getTextComponent().copy().withStyle(ChatFormatting.GOLD)));
        lines.add(Component.translatable("tooltip.qio_drives.hint.amount",
                Component.literal(String.format("%,d mB", chemical.getAmount())).withStyle(ChatFormatting.AQUA)));
        lines.add(Component.translatable("tooltip.qio_drives.hint.chemical_filter.left_click").withStyle(ChatFormatting.GRAY));
        int textWidth = 0;
        for (Component line : lines) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        int width = textWidth + 12;
        int height = lines.size() * font.lineHeight + 8;
        int minX = 4 - guiLeft;
        int maxX = minecraft.getWindow().getGuiScaledWidth() - 4 - guiLeft;
        int minY = 4 - guiTop;
        int maxY = minecraft.getWindow().getGuiScaledHeight() - 4 - guiTop;
        int x = relativeMouseX - 18 - width;
        x = Math.max(minX, Math.min(x, maxX - width));
        int y = relativeMouseY - 8;
        y = Math.max(minY, Math.min(y, maxY - height));
        graphics.renderTooltip(font, lines, Optional.empty(), ItemStack.EMPTY, x, y);
    }
}
