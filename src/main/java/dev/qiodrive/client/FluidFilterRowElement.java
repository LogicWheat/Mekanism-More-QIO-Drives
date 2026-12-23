package dev.qiodrive.client;

import dev.qiodrive.port.FluidFilter;
import java.util.List;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.button.RadioButton;
import mekanism.client.gui.element.scroll.GuiScrollBar;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.render.IFancyFontRenderer.TextAlignment;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.MekanismLang;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Native-looking row for a saved fluid filter. These rows share Mekanism's
 * {@link GuiScrollBar} and three visible row slots with native item/tag/mod
 * filters: native rows occupy indices below the native count, our rows occupy
 * the remaining slots in the same combined scroll range.
 */
public final class FluidFilterRowElement extends GuiElement {
    private static final ResourceLocation TEXTURE =
            MekanismUtils.getResource(ResourceType.GUI_BUTTON, "filter_holder.png");

    private final TileEntityQIOFilterHandler tile;
    private final GuiScrollBar scrollBar;
    private final int row;
    private final GuiSlot slot;
    private final RadioButton toggleButton;

    public FluidFilterRowElement(IGuiWrapper gui, TileEntityQIOFilterHandler tile, GuiScrollBar scrollBar, int row) {
        super(gui, 10, 31 + row * 22, 202, 22);
        this.tile = tile;
        this.scrollBar = scrollBar;
        this.row = row;
        slot = addChild(new GuiSlot(SlotType.NORMAL, gui, relativeX + 2, relativeY + 2));
        toggleButton = addChild(new RadioButton(gui, relativeX + width - RadioButton.RADIO_SIZE - 17,
                relativeY + (height / 2) - (RadioButton.RADIO_SIZE / 2), this::isEnabled,
                (element, mouseX, mouseY) -> {
                    int index = getFluidIndex();
                    if (index >= 0) {
                        ClientPortFilters.toggle(tile.getBlockPos(), index);
                    }
                    return true;
                },
                MekanismLang.FILTER_STATE.translate(EnumColor.BRIGHT_GREEN, MekanismLang.MODULE_ENABLED_LOWER),
                MekanismLang.FILTER_STATE.translate(EnumColor.RED, MekanismLang.MODULE_DISABLED_LOWER)));
        updateChildVisibility();
    }

    private int getFluidIndex() {
        int actual = scrollBar.getCurrentSelection() + row;
        int fluidIndex = actual - tile.getFilterManager().count();
        List<FluidFilter> filters = ClientPortFilters.get(tile.getBlockPos()).filters();
        return fluidIndex >= 0 && fluidIndex < filters.size() ? fluidIndex : -1;
    }

    @Nullable
    private FluidFilter getFilter() {
        int index = getFluidIndex();
        if (index < 0) {
            return null;
        }
        List<FluidFilter> filters = ClientPortFilters.get(tile.getBlockPos()).filters();
        return index < filters.size() ? filters.get(index) : null;
    }

    private boolean isEnabled() {
        FluidFilter filter = getFilter();
        return filter != null && filter.enabled();
    }

    private void updateChildVisibility() {
        boolean show = getFilter() != null;
        slot.visible = show;
        toggleButton.visible = show;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        updateChildVisibility();
        if (getFilter() == null) {
            return;
        }
        boolean hovered = mouseX >= getX() && mouseX < getX() + width && mouseY >= getY() && mouseY < getY() + height;
        graphics.blit(TEXTURE, relativeX, relativeY, width, height, 0, hovered ? 0 : 29, 156, 29, 156, 58);
        GuiUtils.fill(graphics, relativeX, relativeY, width, height, MekanismRenderer.getColorARGB(EnumColor.AQUA, 0.3F));
    }

    @Override
    public void renderForeground(GuiGraphics graphics, int mouseX, int mouseY) {
        FluidFilter filter = getFilter();
        if (filter == null) {
            return;
        }
        ClientFluidIcons.drawFluidIcon(graphics, relativeX + 3, relativeY + 3, filter.fluid());
        int textWidth = toggleButton.getRelativeX() - relativeX - 20;
        drawScrollingString(graphics, filter.fluid().getHoverName(), 19, 3, TextAlignment.LEFT, titleTextColor(), textWidth, 3, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        FluidFilter filter = getFilter();
        if (filter == null) {
            return false;
        }
        boolean inside = mouseX >= getX() && mouseX < getX() + width && mouseY >= getY() && mouseY < getY() + height;
        if (!inside) {
            return false;
        }
        int index = getFluidIndex();
        // Handle the row click before the widget fallback consumes it; keep the toggle button clickable.
        if (button == 0 && index >= 0 && !toggleButton.isMouseOver(mouseX, mouseY)) {
            gui().addWindow(new GuiFluidFilterWindow(gui(), tile, index, filter.fluid()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button) || inside;
    }
}
