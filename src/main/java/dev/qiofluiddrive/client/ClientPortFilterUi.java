package dev.qiofluiddrive.client;

import dev.qiofluiddrive.port.FluidFilter;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import java.util.List;
import mekanism.client.gui.GuiMekanismTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Compact fluid-filter panel drawn alongside Mekanism's QIO importer/exporter
 * screen. Rendering and hit-testing share the same layout constants below.
 */
final class ClientPortFilterUi {
    static final int WIDTH = 176;
    static final int HEIGHT = 198;
    static final int MAX_VISIBLE_ROWS = 7;
    static final int ROW_HEIGHT = 16;

    private static final int PANEL_BG = 0xE2181210;
    private static final int PANEL_BG_ALT = 0xF02A201C;
    private static final int COPPER = 0xFFC87456;
    private static final int COPPER_DARK = 0xFF7A4531;
    private static final int COPPER_BRIGHT = 0xFFFFC59B;
    private static final int TEXT = 0xFFF3E6DB;
    private static final int TEXT_DIM = 0xFFBBA99A;
    private static final int GREEN = 0xFF7BE3A2;
    private static final int RED = 0xFFE97A6A;

    private static int scrollOffset;
    private static Screen scrollScreen;

    private ClientPortFilterUi() {
    }

    record Layout(int x, int y, int width, int height, BlockPos pos) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + width && my >= y && my < y + height;
        }

        int slotX() {
            return x + 8;
        }

        int slotY() {
            return y + 22;
        }

        int rowsY() {
            return y + 54;
        }

        int rowY(int row) {
            return rowsY() + row * ROW_HEIGHT;
        }

        int toggleX() {
            return x + 125;
        }

        int removeX() {
            return x + 151;
        }
    }

    static Layout layout(GuiMekanismTile<?, ?> gui) {
        int prefX = gui.getGuiLeft() + gui.getXSize() + 6;
        int x = Math.max(4, Math.min(prefX, gui.width - WIDTH - 4));
        int y = Math.max(4, Math.min(gui.getGuiTop(), gui.height - HEIGHT - 4));
        return new Layout(x, y, WIDTH, HEIGHT, gui.getTileEntity().getBlockPos());
    }

    static boolean isOverSlot(Layout layout, double mx, double my) {
        return mx >= layout.slotX() && mx < layout.slotX() + 18 && my >= layout.slotY() && my < layout.slotY() + 18;
    }

    static boolean isOverToggle(Layout layout, double mx, double my, int row) {
        int ry = layout.rowY(row);
        return mx >= layout.toggleX() && mx < layout.toggleX() + 21 && my >= ry + 2 && my < ry + 14;
    }

    static boolean isOverRemove(Layout layout, double mx, double my, int row) {
        int ry = layout.rowY(row);
        return mx >= layout.removeX() && mx < layout.removeX() + 16 && my >= ry + 2 && my < ry + 14;
    }

    static int scrollOffset(Screen screen) {
        if (scrollScreen != screen) {
            scrollScreen = screen;
            scrollOffset = 0;
        }
        return scrollOffset;
    }

    static void scroll(Screen screen, double delta) {
        int old = scrollOffset(screen);
        int next = old + (delta < 0 ? 1 : -1);
        scrollOffset = Math.max(0, next);
    }

    static boolean handleClick(Screen screen, Layout layout, double mx, double my, int button,
            net.minecraft.world.item.ItemStack carried, FluidStack contained) {
        FluidFilterSnapshot snapshot = ClientPortFilters.get(layout.pos());
        List<FluidFilter> filters = snapshot.filters();
        int visible = Math.min(MAX_VISIBLE_ROWS, Math.max(0, filters.size() - scrollOffset(screen)));
        if (isOverSlot(layout, mx, my) && button == 0 && !contained.isEmpty()) {
            // Left click on the filter slot marks the container item itself using
            // Mekanism's native item-stack filter list.
            ClientPortFilters.markItem(layout.pos(), carried);
            return true;
        }
        if (button == 1 && !contained.isEmpty()) {
            // Right click anywhere on the fluid panel with a fluid container
            // marks the fluid inside the container.
            ClientPortFilters.addFluid(layout.pos(), contained);
            return true;
        }
        if (button == 0) {
            for (int row = 0; row < visible; row++) {
                int global = scrollOffset(screen) + row;
                if (isOverToggle(layout, mx, my, row)) {
                    ClientPortFilters.toggle(layout.pos(), global);
                    return true;
                }
                if (isOverRemove(layout, mx, my, row)) {
                    ClientPortFilters.remove(layout.pos(), global);
                    return true;
                }
            }
        }
        return false;
    }

    static void render(GuiGraphics graphics, Screen screen, Layout layout) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        int x = layout.x(), y = layout.y();
        FluidFilterSnapshot snapshot = ClientPortFilters.get(layout.pos());
        List<FluidFilter> filters = snapshot.filters();
        int maxScroll = Math.max(0, filters.size() - MAX_VISIBLE_ROWS);
        if (scrollOffset(screen) > maxScroll) {
            scrollOffset = maxScroll;
        }
        int scroll = scrollOffset(screen);
        int visible = Math.min(MAX_VISIBLE_ROWS, Math.max(0, filters.size() - scroll));

        graphics.fill(x, y, x + WIDTH, y + HEIGHT, PANEL_BG);
        drawBorder(graphics, x, y, WIDTH, HEIGHT);
        graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.title"), x + 7, y + 6, COPPER_BRIGHT, false);
        // Ghost / drop slot.
        graphics.fill(layout.slotX(), layout.slotY(), layout.slotX() + 18, layout.slotY() + 18, 0xFF100C0A);
        drawInnerSlotBorder(graphics, layout.slotX(), layout.slotY(), 18, 18);
        if (!filters.isEmpty()) {
            FluidStack preview = filters.get(filters.size() - 1).fluid();
            drawFluidSwatch(graphics, preview, layout.slotX() + 3, layout.slotY() + 3, 12);
        } else {
            graphics.drawString(font, "+", layout.slotX() + 6, layout.slotY() + 5, TEXT_DIM, false);
        }
        graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.drop"), layout.slotX() + 23, layout.slotY() + 1, TEXT, false);
        graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.left"), layout.slotX() + 23, layout.slotY() + 11, TEXT_DIM, false);

        if (filters.isEmpty()) {
            graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.empty"), x + 9, layout.rowsY() + 4, TEXT_DIM, false);
            graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.empty2"), x + 9, layout.rowsY() + 15, TEXT_DIM, false);
        } else {
            for (int row = 0; row < visible; row++) {
                FluidFilter filter = filters.get(scroll + row);
                int ry = layout.rowY(row);
                graphics.fill(x + 5, ry, x + WIDTH - 5, ry + ROW_HEIGHT - 1, PANEL_BG_ALT);
                drawFluidSwatch(graphics, filter.fluid(), x + 9, ry + 4, 8);
                String name = font.plainSubstrByWidth(filter.fluid().getHoverName().getString(), 90);
                graphics.drawString(font, name, x + 21, ry + 4, filter.enabled() ? TEXT : TEXT_DIM, false);
                drawSmallButton(graphics, font, layout.toggleX(), ry + 2, 21, 12,
                        filter.enabled() ? "ON" : "OFF", filter.enabled() ? GREEN : RED);
                drawSmallButton(graphics, font, layout.removeX(), ry + 2, 16, 12, "x", RED);
            }
            if (filters.size() > MAX_VISIBLE_ROWS) {
                graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.more", maxScroll + scroll + 1, filters.size()),
                        x + 8, y + HEIGHT - 25, TEXT_DIM, false);
            }
        }
        graphics.drawString(font, Component.translatable("gui.qio-fluid-drive.port.fallback"), x + 7, y + HEIGHT - 13, TEXT_DIM, false);
    }

    static int height() {
        return HEIGHT;
    }

    private static void drawFluidSwatch(GuiGraphics graphics, FluidStack stack, int x, int y, int size) {
        int color = 0xFF000000 | (IClientFluidTypeExtensions.of(stack.getFluid()).getTintColor(stack) & 0xFFFFFF);
        graphics.fill(x, y, x + size, y + size, color);
        graphics.fill(x, y, x + size, y + 1, 0x80FFFFFF);
        graphics.fill(x, y + size - 1, x + size, y + size, 0x66000000);
    }

    private static void drawSmallButton(GuiGraphics graphics, Font font, int x, int y, int width, int height,
            String label, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF1B1310);
        graphics.fill(x, y, x + width, y + 1, COPPER_DARK);
        graphics.fill(x, y + height - 1, x + width, y + height, COPPER_DARK);
        graphics.fill(x, y, x + 1, y + height, COPPER_DARK);
        graphics.fill(x + width - 1, y, x + width, y + height, COPPER_DARK);
        int tx = x + (width - font.width(label)) / 2;
        graphics.drawString(font, label, tx, y + 2, color, false);
    }

    private static void drawBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + 1, COPPER);
        graphics.fill(x, y + height - 1, x + width, y + height, COPPER_DARK);
        graphics.fill(x, y, x + 1, y + height, COPPER);
        graphics.fill(x + width - 1, y, x + width, y + height, COPPER_DARK);
    }

    private static void drawInnerSlotBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + 1, COPPER_DARK);
        graphics.fill(x, y, x + 1, y + height, COPPER_DARK);
        graphics.fill(x, y + height - 1, x + width, y + height, COPPER);
        graphics.fill(x + width - 1, y, x + width, y + height, COPPER);
    }
}
