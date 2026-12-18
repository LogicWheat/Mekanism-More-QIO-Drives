package dev.qiofluiddrive.client;

import dev.qiofluiddrive.port.FluidFilter;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import java.util.List;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Modal fluid-filter manager opened from the "Fluid" entry that our mixins add
 * to Mekanism's "Create New Filter" dialog. Fluids can be dropped from JEI or
 * EMI, or marked from a carried fluid container. Saved entries can be toggled
 * and removed immediately; the server remains authoritative.
 */
public final class GuiFluidFilterWindow extends GuiWindow {
    private static final int WIDTH = 176;
    private static final int HEIGHT = 160;
    private static final int MAX_VISIBLE_ROWS = 5;
    private static final int ROW_HEIGHT = 16;
    private static final int SLOT_X = 10;
    private static final int SLOT_Y = 22;
    private static final int SLOT_SIZE = 18;
    private static final int ROWS_Y = 62;
    private static final int TOGGLE_X = 124;
    private static final int REMOVE_X = 151;

    private static final int TEXT = 0xFF303030;
    private static final int TEXT_DIM = 0xFF666666;
    private static final int ROW_HOVER = 0x35FFFFFF;
    private static final int ROW_ALT = 0x18000000;
    private static final int SLOT_BG = 0xFF16110E;
    private static final int COPPER = 0xFFC87456;
    private static final int COPPER_DARK = 0xFF7A4531;
    private static final int GREEN = 0xFF2E8B57;
    private static final int RED = 0xFFB84A3A;

    private final TileEntityQIOFilterHandler tile;
    private int scrollOffset;
    private int ticks;

    public GuiFluidFilterWindow(IGuiWrapper gui, TileEntityQIOFilterHandler tile) {
        super(gui, (gui.getXSize() - WIDTH) / 2, 20, WIDTH, HEIGHT, SelectedWindowData.UNSPECIFIED);
        this.tile = tile;
    }

    public Rect2i ghostSlotArea() {
        return new Rect2i(getX() + SLOT_X, getY() + SLOT_Y, SLOT_SIZE, SLOT_SIZE);
    }

    private boolean inside(double mouseX, double mouseY) {
        return mouseX >= getX() && mouseX < getX() + getWidth() && mouseY >= getY() && mouseY < getY() + getHeight();
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (ticks % 10 == 1) {
            ClientPortFilters.request(tile.getBlockPos());
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (inside(mouseX, mouseY)) {
            List<FluidFilter> filters = ClientPortFilters.get(tile.getBlockPos()).filters();
            int maxScroll = Math.max(0, filters.size() - MAX_VISIBLE_ROWS);
            if (scrollY < 0) {
                scrollOffset = Math.min(maxScroll, scrollOffset + 1);
            } else if (scrollY > 0) {
                scrollOffset = Math.max(0, scrollOffset - 1);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (inside(mouseX, mouseY)) {
            Minecraft minecraft = Minecraft.getInstance();
            ItemStack carried = ClientFluidRendering.carriedFluidContainer(minecraft);
            FluidStack contained = ClientFluidRendering.containedFluid(minecraft);
            int relX = (int) Math.floor(mouseX) - getX();
            int relY = (int) Math.floor(mouseY) - getY();
            boolean overSlot = relX >= SLOT_X && relX < SLOT_X + SLOT_SIZE && relY >= SLOT_Y && relY < SLOT_Y + SLOT_SIZE;
            if (overSlot && button == 0 && !contained.isEmpty()) {
                // Left click keeps the native meaning: mark the container item itself.
                ClientPortFilters.markItem(tile.getBlockPos(), carried);
                close();
                return true;
            }
            if (button == 1 && !contained.isEmpty()) {
                // Right click anywhere in the fluid filter window marks the contained fluid.
                ClientPortFilters.addFluid(tile.getBlockPos(), contained);
                scrollOffset = 0;
                return true;
            }
            List<FluidFilter> filters = ClientPortFilters.get(tile.getBlockPos()).filters();
            int maxScroll = Math.max(0, filters.size() - MAX_VISIBLE_ROWS);
            scrollOffset = Math.min(scrollOffset, maxScroll);
            int visible = Math.min(MAX_VISIBLE_ROWS, Math.max(0, filters.size() - scrollOffset));
            if (button == 0) {
                for (int row = 0; row < visible; row++) {
                    int rowY = ROWS_Y + row * ROW_HEIGHT;
                    int actualIndex = scrollOffset + row;
                    if (relY >= rowY + 2 && relY < rowY + 14) {
                        if (relX >= TOGGLE_X && relX < TOGGLE_X + 21) {
                            ClientPortFilters.toggle(tile.getBlockPos(), actualIndex);
                            return true;
                        }
                        if (relX >= REMOVE_X && relX < REMOVE_X + 16) {
                            ClientPortFilters.remove(tile.getBlockPos(), actualIndex);
                            return true;
                        }
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderForeground(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderForeground(graphics, mouseX, mouseY);
        drawTitleText(graphics, Component.translatable("gui.qio_fluid_drive.fluid_filter.title"), 6);
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        int x = getX();
        int y = getY();
        FluidFilterSnapshot snapshot = ClientPortFilters.get(tile.getBlockPos());
        List<FluidFilter> filters = snapshot.filters();
        int maxScroll = Math.max(0, filters.size() - MAX_VISIBLE_ROWS);
        if (scrollOffset > maxScroll) {
            scrollOffset = maxScroll;
        }
        int scroll = scrollOffset;
        int visible = Math.min(MAX_VISIBLE_ROWS, Math.max(0, filters.size() - scroll));

        // Fluid ghost slot (drop target for JEI/EMI and right-click container gesture).
        int slotX = x + SLOT_X;
        int slotY = y + SLOT_Y;
        graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, SLOT_BG);
        drawSlotBorder(graphics, slotX, slotY, SLOT_SIZE, SLOT_SIZE);
        if (!filters.isEmpty()) {
            ClientFluidIcons.drawFluidIcon(graphics, slotX + 1, slotY + 1, filters.get(filters.size() - 1).fluid());
        } else {
            graphics.drawString(font, "+", slotX + 6, slotY + 5, 0xFFCCB8A8, false);
        }
        graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.drop"), x + 32, y + 22, TEXT, false);
        graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.left"), x + 32, y + 33, TEXT_DIM, false);
        graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.right"), x + 32, y + 44, TEXT_DIM, false);

        if (filters.isEmpty()) {
            graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.empty"), x + 12, y + ROWS_Y + 5, TEXT_DIM, false);
            graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.empty2"), x + 12, y + ROWS_Y + 17, TEXT_DIM, false);
        } else {
            for (int row = 0; row < visible; row++) {
                int rowY = y + ROWS_Y + row * ROW_HEIGHT;
                int relY = mouseY - y;
                boolean hovered = inside(mouseX, mouseY) && relY >= ROWS_Y + row * ROW_HEIGHT && relY < ROWS_Y + (row + 1) * ROW_HEIGHT;
                if (hovered) {
                    graphics.fill(x + 6, rowY, x + WIDTH - 6, rowY + ROW_HEIGHT - 1, ROW_HOVER);
                } else if ((row & 1) == 1) {
                    graphics.fill(x + 6, rowY, x + WIDTH - 6, rowY + ROW_HEIGHT - 1, ROW_ALT);
                }
                FluidFilter filter = filters.get(scroll + row);
                ClientFluidIcons.drawFluidIcon(graphics, x + 9, rowY, filter.fluid());
                String name = font.plainSubstrByWidth(filter.fluid().getHoverName().getString(), 88);
                graphics.drawString(font, name, x + 29, rowY + 4, filter.enabled() ? TEXT : TEXT_DIM, false);
                drawSmallButton(graphics, font, x + TOGGLE_X, rowY + 2, 21, 12, filter.enabled() ? "ON" : "OFF",
                        filter.enabled() ? GREEN : RED);
                drawSmallButton(graphics, font, x + REMOVE_X, rowY + 2, 16, 12, "x", RED);
            }
            if (filters.size() > MAX_VISIBLE_ROWS) {
                graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.more",
                        scroll + 1, scroll + visible), x + 10, y + HEIGHT - 15, TEXT_DIM, false);
            }
        }
        if (filters.size() <= MAX_VISIBLE_ROWS) {
            graphics.drawString(font, Component.translatable("gui.qio_fluid_drive.fluid_filter.fallback"), x + 10, y + HEIGHT - 15, TEXT_DIM, false);
        }
        if (inside(mouseX, mouseY) && !ClientFluidRendering.containedFluid(minecraft).isEmpty()) {
            ClientFluidRendering.renderContainerHint(graphics, mouseX, mouseY, ClientFluidRendering.HintContext.PORT_FILTER);
        }
    }

    private static void drawSlotBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + 1, COPPER_DARK);
        graphics.fill(x, y, x + 1, y + height, COPPER_DARK);
        graphics.fill(x, y + height - 1, x + width, y + height, COPPER);
        graphics.fill(x + width - 1, y, x + width, y + height, COPPER);
    }

    private static void drawSmallButton(GuiGraphics graphics, Font font, int x, int y, int width, int height,
            String label, int background) {
        graphics.fill(x, y, x + width, y + height, background);
        graphics.fill(x, y, x + width, y + 1, 0x55FFFFFF);
        graphics.fill(x, y + height - 1, x + width, y + height, 0x66000000);
        int tx = x + (width - font.width(label)) / 2;
        graphics.drawString(font, label, tx, y + 2, 0xFFFFFFFF, true);
    }
}
