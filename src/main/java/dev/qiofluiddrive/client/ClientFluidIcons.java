package dev.qiofluiddrive.client;

import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.FluidTextureType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.neoforged.neoforge.fluids.FluidStack;

/** Renders a fluid's tinted still texture inside inventory-style GUI slots. */
public final class ClientFluidIcons {
    private ClientFluidIcons() {
    }

    public static void drawFluidIcon(GuiGraphics graphics, int x, int y, FluidStack fluid) {
        if (fluid.isEmpty()) {
            return;
        }
        // One millibucket identity stack is enough to select the tinted still sprite.
        FluidStack iconStack = new FluidStack(fluid.getFluidHolder(), 1, fluid.getComponentsPatch());
        TextureAtlasSprite sprite = MekanismRenderer.getFluidTexture(iconStack, FluidTextureType.STILL);
        MekanismRenderer.color(graphics, iconStack);
        graphics.blit(x, y, 0, 16, 16, sprite);
        MekanismRenderer.resetColor(graphics);
    }
}
