package dev.qiofluiddrive.client;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** Draws the real tinted Mekanism gas/chemical sprite inside QIO entries. */
public final class ClientChemicalIcons {
    private ClientChemicalIcons() {
    }

    public static void drawChemicalIcon(GuiGraphics graphics, int x, int y, ChemicalStack chemical) {
        if (chemical.isEmpty()) {
            return;
        }
        int color = MekanismRenderer.getTint(chemical.getChemicalHolder());
        TextureAtlasSprite sprite = MekanismRenderer.getChemicalTexture(chemical);
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        graphics.blit(x, y, 0, 16, 16, sprite, red, green, blue, 1.0F);
    }
}
