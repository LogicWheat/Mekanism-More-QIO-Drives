package dev.qiofluiddrive.client;

import java.util.List;
import mekanism.api.chemical.ChemicalStack;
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
import org.jetbrains.annotations.Nullable;

/**
 * Native-style chemical filter editor, matching Mekanism's GuiFilter and our
 * fluid editor: grey 185x90 window, dark status screen, ghost slot, Cancel/Delete
 * and Save buttons. Supports JEI/EMI chemical drags and left-click marking from a
 * carried dropper or chemical tank.
 */
public final class GuiChemicalFilterWindow extends GuiWindow {
    private static final int WIDTH = 185;
    private static final int HEIGHT = 90;
    private static final int SLOT_X = 7;
    private static final int SLOT_Y = 18;

    private final TileEntityQIOFilterHandler tile;
    private final int editIndex;
    private ChemicalStack draft;
    private Component status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
    private int ticker;

    public GuiChemicalFilterWindow(IGuiWrapper gui, TileEntityQIOFilterHandler tile, int editIndex,
            @Nullable ChemicalStack initialChemical) {
        super(gui, (gui.getXSize() - WIDTH) / 2, 15, WIDTH, HEIGHT, SelectedWindowData.UNSPECIFIED);
        this.tile = tile;
        this.editIndex = editIndex;
        this.draft = normalize(initialChemical);
        init();
    }

    public GuiChemicalFilterWindow(IGuiWrapper gui, TileEntityQIOFilterHandler tile) {
        this(gui, tile, -1, null);
    }

    private static ChemicalStack normalize(@Nullable ChemicalStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        return new ChemicalStack(stack.getChemicalHolder(), 1);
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
                        ClientPortFilters.removeChemical(tile.getBlockPos(), editIndex);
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
            status = Component.translatable("gui.qio_drives.chemical_filter.select_first").withStyle(ChatFormatting.DARK_RED);
            ticker = 100;
            return;
        }
        if (editIndex >= 0) {
            ClientPortFilters.setChemical(tile.getBlockPos(), editIndex, draft);
        } else {
            ClientPortFilters.addChemical(tile.getBlockPos(), draft);
        }
        close();
    }

    /** Called by JEI/EMI drop handlers and carried-container marking. */
    public void setDraft(ChemicalStack chemical) {
        ChemicalStack normalized = normalize(chemical);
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
            ChemicalStack contained = ClientChemicalRendering.containedChemical(
                    ClientFluidRendering.carriedFluidContainer(Minecraft.getInstance()));
            if (!contained.isEmpty()) {
                int relX = (int) Math.floor(mouseX) - getX();
                int relY = (int) Math.floor(mouseY) - getY();
                boolean overSlot = relX >= SLOT_X && relX < SLOT_X + 18 && relY >= SLOT_Y && relY < SLOT_Y + 18;
                if (button == 0 && overSlot) {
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
                ? "gui.qio_drives.chemical_filter.edit_title"
                : "gui.qio_drives.chemical_filter.new_title";
        drawTitleText(graphics, Component.translatable(titleKey), 6);
        if (!draft.isEmpty()) {
            ClientChemicalIcons.drawChemicalIcon(graphics, relativeX + SLOT_X + 1, relativeY + SLOT_Y + 1, draft);
        }
        if (inside(mouseX, mouseY)) {
            ChemicalStack contained = ClientChemicalRendering.containedChemical(
                    ClientFluidRendering.carriedFluidContainer(Minecraft.getInstance()));
            if (!contained.isEmpty()) {
                ClientChemicalRendering.renderFilterHintRelative(graphics,
                        mouseX - gui().getGuiLeft(), mouseY - gui().getGuiTop(),
                        gui().getGuiLeft(), gui().getGuiTop(), contained);
            }
        }
    }
}
