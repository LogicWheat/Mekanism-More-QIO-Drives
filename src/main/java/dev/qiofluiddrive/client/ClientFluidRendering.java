package dev.qiofluiddrive.client;

import dev.qiofluiddrive.qio.FluidNetworkSnapshot;
import dev.qiofluiddrive.storage.StoredFluid;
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
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

final class ClientFluidRendering {
    private static final int PANEL_BG = 0xD0181210;
    private static final int PANEL_BORDER = 0xFFC87456;
    private static final int PANEL_BORDER_DARK = 0xFF7A4531;
    private static final int TEXT = 0xFFF3E6DB;
    private static final int TEXT_DIM = 0xFFBBA99A;
    private static final int TEXT_VALUE = 0xFFFFC59B;
    private static final int PANEL_WIDTH = 152;
    private static final int MAX_VISIBLE_FLUIDS = 9;

    private ClientFluidRendering() {
    }

    static boolean isMouseOver(AbstractContainerScreen<?> screen, int mouseX, int mouseY) {
        return mouseX >= screen.getGuiLeft() && mouseX < screen.getGuiLeft() + screen.getXSize()
                && mouseY >= screen.getGuiTop() && mouseY < screen.getGuiTop() + screen.getYSize();
    }

    static ItemStack carriedFluidContainer(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.player.containerMenu == null) {
            return ItemStack.EMPTY;
        }
        return minecraft.player.containerMenu.getCarried();
    }

    static FluidStack containedFluid(Minecraft minecraft) {
        ItemStack stack = carriedFluidContainer(minecraft);
        if (stack.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
    }

    static void renderFluidPanel(GuiGraphics graphics, AbstractContainerScreen<?> screen) {
        FluidNetworkSnapshot snapshot = ClientFluidState.get();
        if (snapshot.totalCapacity() <= 0) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        int left = screen.getGuiLeft() + screen.getXSize() + 6;
        int top = screen.getGuiTop();
        List<StoredFluid> fluids = snapshot.fluids();
        int visible = Math.min(MAX_VISIBLE_FLUIDS, fluids.size());
        int height = 34 + Math.max(1, visible) * 13 + (fluids.size() > visible ? 11 : 0);

        graphics.fill(left, top, left + PANEL_WIDTH, top + height, PANEL_BG);
        drawCopperBorder(graphics, left, top, PANEL_WIDTH, height);
        graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.fluids"), left + 5, top + 5, TEXT, false);
        String amount = String.format("%,d / %,d mB", snapshot.totalAmount(), snapshot.totalCapacity());
        graphics.drawString(font, amount, left + 5, top + 17, TEXT_VALUE, false);
        int y = top + 32;
        if (visible == 0) {
            graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.empty").withStyle(ChatFormatting.GRAY),
                    left + 5, y, TEXT_DIM, false);
        } else {
            for (int i = 0; i < visible; i++) {
                StoredFluid stored = fluids.get(i);
                FluidStack icon = new FluidStack(stored.key().fluid(), 1, stored.key().components());
                int color = 0xFF000000 | (IClientFluidTypeExtensions.of(icon.getFluid()).getTintColor(icon) & 0xFFFFFF);
                graphics.fill(left + 5, y + 1, left + 13, y + 9, color);
                graphics.fill(left + 4, y, left + 14, y + 1, 0xFFE0A080);
                graphics.fill(left + 4, y + 9, left + 14, y + 10, 0xFF6A3A28);
                String name = font.plainSubstrByWidth(icon.getHoverName().getString(), 76);
                graphics.drawString(font, name, left + 17, y + 1, TEXT, false);
                String value = formatCompact(stored.amount());
                int valueWidth = font.width(value);
                graphics.drawString(font, value, left + PANEL_WIDTH - 5 - valueWidth, y + 1, TEXT_VALUE, false);
                y += 13;
            }
            if (fluids.size() > visible) {
                graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.more", fluids.size() - visible),
                        left + 5, y + 1, TEXT_DIM, false);
            }
        }
    }

    enum HintContext {
        DASHBOARD,
        PORT_FILTER
    }

    static void renderContainerHint(GuiGraphics graphics, int mouseX, int mouseY, HintContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        FluidStack fluid = containedFluid(minecraft);
        if (fluid.isEmpty()) {
            return;
        }
        Font font = minecraft.font;
        List<Component> lines = new ArrayList<>(4);
        lines.add(Component.translatable("tooltip.qio-fluid-drive.hint.fluid",
                fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD)));
        lines.add(Component.translatable("tooltip.qio-fluid-drive.hint.amount",
                Component.literal(String.format("%,d mB", fluid.getAmount())).withStyle(ChatFormatting.AQUA)));
        String leftKey = context == HintContext.PORT_FILTER
                ? "tooltip.qio-fluid-drive.hint.port.left_click"
                : "tooltip.qio-fluid-drive.hint.left_click";
        String rightKey = context == HintContext.PORT_FILTER
                ? "tooltip.qio-fluid-drive.hint.port.right_click"
                : "tooltip.qio-fluid-drive.hint.right_click";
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
        graphics.fill(x, y, x + width, y + height, PANEL_BG);
        drawCopperBorder(graphics, x, y, width, height);
        int lineY = y + 5;
        for (Component line : lines) {
            graphics.drawString(font, line, x + 5, lineY, TEXT, false);
            lineY += font.lineHeight;
        }
    }

    private static void drawCopperBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + 1, PANEL_BORDER);
        graphics.fill(x, y + height - 1, x + width, y + height, PANEL_BORDER_DARK);
        graphics.fill(x, y, x + 1, y + height, PANEL_BORDER);
        graphics.fill(x + width - 1, y, x + width, y + height, PANEL_BORDER_DARK);
    }

    private static String formatCompact(long amount) {
        if (amount >= 1_000_000_000_000L) {
            return String.format("%.2fT mB", amount / 1_000_000_000_000.0);
        } else if (amount >= 1_000_000_000L) {
            return String.format("%.2fG mB", amount / 1_000_000_000.0);
        } else if (amount >= 1_000_000L) {
            return String.format("%.2fM mB", amount / 1_000_000.0);
        } else if (amount >= 1_000L) {
            return String.format("%.2fK mB", amount / 1_000.0);
        }
        return amount + " mB";
    }
}
