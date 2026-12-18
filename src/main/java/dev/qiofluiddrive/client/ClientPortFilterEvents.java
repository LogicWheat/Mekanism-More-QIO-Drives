package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.client.ClientPortFilterUi.Layout;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import java.util.List;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Drives the fluid-filter side panel on Mekanism's QIO importer/exporter
 * screens. All interactions are handled before the underlying Mekanism GUI so
 * the native item-filter UI remains untouched.
 */
@EventBusSubscriber(modid = QIOFluidDrive.MOD_ID, value = Dist.CLIENT)
public final class ClientPortFilterEvents {
    private static Screen lastScreen;
    private static long lastRequestTick = Long.MIN_VALUE;

    private ClientPortFilterEvents() {
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof GuiQIOFilterHandler<?> gui)) {
            return;
        }
        Layout layout = ClientPortFilterUi.layout(gui);
        if (!layout.contains(event.getMouseX(), event.getMouseY())) {
            return;
        }
        // Consume every click on the panel, even empty areas, so Mekanism's GUI never sees it.
        event.setCanceled(true);
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack carried = ClientFluidRendering.carriedFluidContainer(minecraft);
        FluidStack contained = ClientFluidRendering.containedFluid(minecraft);
        ClientPortFilterUi.handleClick(gui, layout, event.getMouseX(), event.getMouseY(), event.getButton(), carried, contained);
    }

    @SubscribeEvent
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (event.getScreen() instanceof GuiQIOFilterHandler<?> gui) {
            Layout layout = ClientPortFilterUi.layout(gui);
            if (layout.contains(event.getMouseX(), event.getMouseY())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof GuiQIOFilterHandler<?> gui)) {
            return;
        }
        Layout layout = ClientPortFilterUi.layout(gui);
        if (layout.contains(event.getMouseX(), event.getMouseY())) {
            ClientPortFilterUi.scroll(gui, event.getScrollDeltaY());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderPost(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof GuiQIOFilterHandler<?> gui)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        long gameTime = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (lastScreen != gui || lastRequestTick == Long.MIN_VALUE || gameTime - lastRequestTick >= 10L || gameTime < lastRequestTick) {
            lastScreen = gui;
            lastRequestTick = gameTime;
            ClientPortFilters.request(gui.getTileEntity().getBlockPos());
        }
        Layout layout = ClientPortFilterUi.layout(gui);
        ClientPortFilterUi.render(event.getGuiGraphics(), gui, layout);
        boolean overPanel = layout.contains(event.getMouseX(), event.getMouseY());
        boolean overGui = ClientFluidRendering.isMouseOver(gui, event.getMouseX(), event.getMouseY());
        if (overPanel || overGui) {
            FluidStack contained = ClientFluidRendering.containedFluid(minecraft);
            if (!contained.isEmpty()) {
                ClientFluidRendering.renderContainerHint(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(),
                        ClientFluidRendering.HintContext.PORT_FILTER);
            }
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientPortFilters.clearAll();
        lastScreen = null;
        lastRequestTick = Long.MIN_VALUE;
    }
}
