package dev.qiofluiddrive.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
        renderContainerHintAt(graphics, mouseX, mouseY, context, 4, minecraft.getWindow().getGuiScaledWidth() - 4,
                4, minecraft.getWindow().getGuiScaledHeight() - 4);
    }

    /**
     * Same hint rendered from a Mekanism GuiWindow while its pose is translated
     * by the GUI origin. Mouse coordinates and bounds are converted to that space.
     */
    public static void renderContainerHintRelative(GuiGraphics graphics, int relativeMouseX, int relativeMouseY,
            int guiLeft, int guiTop, HintContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        renderContainerHintAt(graphics, relativeMouseX, relativeMouseY, context,
                4 - guiLeft, minecraft.getWindow().getGuiScaledWidth() - 4 - guiLeft,
                4 - guiTop, minecraft.getWindow().getGuiScaledHeight() - 4 - guiTop);
    }

    private static void renderContainerHintAt(GuiGraphics graphics, int mouseX, int mouseY, HintContext context,
            int minX, int maxX, int minY, int maxY) {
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
        if (context == HintContext.PORT_FILTER) {
            // The fluid filter editor only uses left click on the ghost slot; right click is not bound.
            lines.add(Component.translatable("tooltip.qio_fluid_drive.hint.port.left_click").withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.qio_fluid_drive.hint.left_click").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("tooltip.qio_fluid_drive.hint.right_click").withStyle(ChatFormatting.GRAY));
        }
        int textWidth = 0;
        for (Component line : lines) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        int width = textWidth + 12;
        int height = lines.size() * font.lineHeight + 8;
        // Position the native-style tooltip entirely to the left of the held item.
        int x = mouseX - 18 - width;
        x = Math.max(minX, Math.min(x, maxX - width));
        int y = mouseY - 8;
        y = Math.max(minY, Math.min(y, maxY - height));
        // Use Minecraft's own tooltip rendering: opaque black box, border and proper z-layer,
        // so QIO slot icons/counts and other native tooltips never show through the hint.
        graphics.renderTooltip(font, lines, Optional.empty(), ItemStack.EMPTY, x, y);
    }
}
