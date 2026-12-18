package dev.qiofluiddrive.client;

import dev.qiofluiddrive.port.FluidFilter;
import java.util.List;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.button.TranslationButton;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * Native-style fluid filter editor modelled directly after Mekanism's
 * {@code GuiFilter}: grey 185x90 window, dark status screen, ghost slot and
 * Cancel/Delete + Save buttons. Supports JEI/EMI drops and marking the fluid in
 * a carried container. The server remains authoritative for the saved list.
 */
public final class GuiFluidFilterWindow extends GuiWindow {
    private static final int WIDTH = 185;
    private static final int HEIGHT = 90;
    private static final int SLOT_X = 7;
    private static final int SLOT_Y = 18;

    private final TileEntityQIOFilterHandler tile;
    private final int editIndex;
    private FluidStack draft;
    private Component status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
    private int ticker;

    public GuiFluidFilterWindow(IGuiWrapper gui, TileEntityQIOFilterHandler tile, int editIndex, @Nullable FluidStack initialFluid) {
        super(gui, (gui.getXSize() - WIDTH) / 2, 15, WIDTH, HEIGHT, SelectedWindowData.UNSPECIFIED);
        this.tile = tile;
        this.editIndex = editIndex;
        this.draft = normalize(initialFluid);
        init();
    }

    public GuiFluidFilterWindow(IGuiWrapper gui, TileEntityQIOFilterHandler tile) {
        this(gui, tile, -1, null);
    }

    private static FluidStack normalize(@Nullable FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(stack.getFluidHolder(), 1, stack.getComponentsPatch());
    }

    private void init() {
        int screenTop = relativeY + 18;
        int screenBottom = screenTop + 42;
        addChild(new GuiInnerScreen(gui(), relativeX + 29, screenTop, 116, 42, this::getScreenText).clearFormat());
        int leftX = relativeX + width / 2 - 61;
        addChild(new TranslationButton(gui(), leftX, screenBottom + 2, 60, 20,
                editIndex >= 0 ? MekanismLang.BUTTON_DELETE : MekanismLang.BUTTON_CANCEL,
                (element, mouseX, mouseY) -> {
                    if (editIndex >= 0) {
                        ClientPortFilters.remove(tile.getBlockPos(), editIndex);
                    }
                    close();
                    return true;
                }));
        addChild(new TranslationButton(gui(), leftX + 62, screenBottom + 2, 60, 20,
                MekanismLang.BUTTON_SAVE, (element, mouseX, mouseY) -> {
                    validateAndSave();
                    return true;
                }));
        addChild(new GuiSlot(SlotType.NORMAL, gui(), relativeX + SLOT_X, relativeY + SLOT_Y).setRenderHover(true));
    }

    private List<Component> getScreenText() {
        return List.of(MekanismLang.STATUS.translate(status));
    }

    private void validateAndSave() {
        if (draft.isEmpty()) {
            status = Component.translatable("gui.qio_fluid_drive.fluid_filter.select_first").withStyle(ChatFormatting.DARK_RED);
            ticker = 100;
            return;
        }
        if (editIndex >= 0) {
            ClientPortFilters.setFluid(tile.getBlockPos(), editIndex, draft);
        } else {
            ClientPortFilters.addFluid(tile.getBlockPos(), draft);
        }
        close();
    }

    /** Called by JEI/EMI drop handlers to mark the dragged fluid as the draft. */
    public void setDraft(FluidStack fluid) {
        FluidStack normalized = normalize(fluid);
        if (normalized.isEmpty()) {
            return;
        }
        this.draft = normalized;
        this.status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
        this.ticker = 0;
    }

    public Rect2i ghostSlotArea() {
        return new Rect2i(getX() + SLOT_X, getY() + SLOT_Y, 18, 18);
    }

    private boolean inside(double mouseX, double mouseY) {
        return mouseX >= getX() && mouseX < getX() + getWidth() && mouseY >= getY() && mouseY < getY() + getHeight();
    }

    @Override
    public void tick() {
        super.tick();
        if (ticker > 0) {
            ticker--;
        } else if (!draft.isEmpty()) {
            status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (inside(mouseX, mouseY)) {
            FluidStack contained = ClientFluidRendering.containedFluid(Minecraft.getInstance());
            if (!contained.isEmpty()) {
                int relX = (int) Math.floor(mouseX) - getX();
                int relY = (int) Math.floor(mouseY) - getY();
                boolean overSlot = relX >= SLOT_X && relX < SLOT_X + 18 && relY >= SLOT_Y && relY < SLOT_Y + 18;
                // In the dedicated fluid filter editor, a carried fluid container directly marks its fluid.
                // Left click on the ghost slot and right click anywhere inside the editor are accepted.
                if (overSlot || button == 1) {
                    setDraft(contained);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderForeground(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderForeground(graphics, mouseX, mouseY);
        String titleKey = editIndex >= 0
                ? "gui.qio_fluid_drive.fluid_filter.edit_title"
                : "gui.qio_fluid_drive.fluid_filter.new_title";
        drawTitleText(graphics, Component.translatable(titleKey), 6);
        if (!draft.isEmpty()) {
            // renderForeground uses GUI-relative coordinates; the ghost slot sits one pixel inside its frame.
            ClientFluidIcons.drawFluidIcon(graphics, relativeX + SLOT_X + 1, relativeY + SLOT_Y + 1, draft);
        }
        // Mouse coordinates are absolute here while the GuiGraphics pose is GUI-relative.
        if (inside(mouseX, mouseY)
                && !ClientFluidRendering.containedFluid(Minecraft.getInstance()).isEmpty()) {
            ClientFluidRendering.renderContainerHintRelative(graphics,
                    mouseX - gui().getGuiLeft(), mouseY - gui().getGuiTop(),
                    gui().getGuiLeft(), gui().getGuiTop(), ClientFluidRendering.HintContext.PORT_FILTER);
        }
    }
}
