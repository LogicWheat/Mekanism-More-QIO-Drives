package dev.qiofluiddrive.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

/** Shared client helpers for cursor-held fluid containers and their copper hint box. */
public final class ClientFluidRendering {
    private static final int HINT_BG = 0xD0181210;
    private static final int HINT_BORDER = 0xFFC87456;
    private static final int HINT_BORDER_DARK = 0xFF7A4531;
    private static final int HINT_TEXT = 0xFFF3E6DB;

    private ClientFluidRendering() {
    }

    public static boolean isMouseOver(AbstractContainerScreen<?> screen, int mouseX, int mouseY) {
        return mouseX >= screen.getGuiLeft() && mouseX < screen.getGuiLeft() + screen.getXSize()
                && mouseY >= screen.getGuiTop() && mouseY < screen.getGuiTop() + screen.getYSize();
    }

    public static ItemStack carriedFluidContainer(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.player.containerMenu == null) {
            return ItemStack.EMPTY;
        }
        return minecraft.player.containerMenu.getCarried();
    }

    public static FluidStack containedFluid(Minecraft minecraft) {
        ItemStack stack = carriedFluidContainer(minecraft);
        if (stack.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
    }

    public enum HintContext {
        DASHBOARD,
        PORT_FILTER
    }

    public static void renderContainerHint(GuiGraphics graphics, int mouseX, int mouseY, HintContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        FluidStack fluid = containedFluid(minecraft);
        if (fluid.isEmpty()) {
            return;
        }
        Font font = minecraft.font;
        List<Component> lines = new ArrayList<>(4);
        lines.add(Component.translatable("tooltip.qio_fluid_drive.hint.fluid",
                fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD)));
        lines.add(Component.translatable("tooltip.qio_fluid_drive.hint.amount",
                Component.literal(String.format("%,d mB", fluid.getAmount())).withStyle(ChatFormatting.AQUA)));
        String leftKey = context == HintContext.PORT_FILTER
                ? "tooltip.qio_fluid_drive.hint.port.left_click"
                : "tooltip.qio_fluid_drive.hint.left_click";
        String rightKey = context == HintContext.PORT_FILTER
                ? "tooltip.qio_fluid_drive.hint.port.right_click"
                : "tooltip.qio_fluid_drive.hint.right_click";
        lines.add(Component.translatable(leftKey).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(rightKey).withStyle(ChatFormatting.GRAY));
        int width = 0;
        for (Component line : lines) {
            width = Math.max(width, font.width(line));
        }
        width += 10;
        int height = lines.size() * font.lineHeight + 7;
        // Position entirely to the left of the held item at the cursor.
        int x = mouseX - 18 - width;
        if (x < 4) {
            x = 4;
        }
        if (x > minecraft.getWindow().getGuiScaledWidth() - width - 4) {
            x = minecraft.getWindow().getGuiScaledWidth() - width - 4;
        }
        int y = mouseY - 8;
        y = Math.max(4, Math.min(y, minecraft.getWindow().getGuiScaledHeight() - height - 4));
        graphics.fill(x, y, x + width, y + height, HINT_BG);
        drawCopperBorder(graphics, x, y, width, height);
        int lineY = y + 5;
        for (Component line : lines) {
            graphics.drawString(font, line, x + 5, lineY, HINT_TEXT, false);
            lineY += font.lineHeight;
        }
    }

    public static void drawCopperBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + 1, HINT_BORDER);
        graphics.fill(x, y + height - 1, x + width, y + height, HINT_BORDER_DARK);
        graphics.fill(x, y, x + 1, y + height, HINT_BORDER);
        graphics.fill(x + width - 1, y, x + width, y + height, HINT_BORDER_DARK);
    }
}
