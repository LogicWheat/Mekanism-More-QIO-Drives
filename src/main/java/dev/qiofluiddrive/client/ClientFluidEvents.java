package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.network.DepositFluidPayload;
import dev.qiofluiddrive.network.RequestFluidStatePayload;
import dev.qiofluiddrive.network.RequestChemicalStatePayload;
import dev.qiofluiddrive.network.DepositChemicalPayload;
import dev.qiofluiddrive.network.SetRedstoneAdapterFilterPayload;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.gui.qio.GuiQIOItemViewer;
import mekanism.client.gui.qio.GuiQIORedstoneAdapter;
import mekanism.common.config.MekanismConfig;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.fluids.FluidStack;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = QIOFluidDrive.MOD_ID, value = Dist.CLIENT)
public final class ClientFluidEvents {
    private static long lastRequestTick = Long.MIN_VALUE;
    private static Screen lastScreen;

    private ClientFluidEvents() {
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT
                || !(event.getScreen() instanceof GuiQIORedstoneAdapter adapter)) {
            return;
        }
        int relX = (int) Math.floor(event.getMouseX()) - adapter.getGuiLeft();
        int relY = (int) Math.floor(event.getMouseY()) - adapter.getGuiTop();
        // The redstone adapter's filter slot is an 18x18 native GuiSlot at (7, 30).
        if (relX < 7 || relX >= 25 || relY < 30 || relY >= 48) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack carried = ClientFluidRendering.carriedFluidContainer(minecraft);
        if (carried.isEmpty()) {
            return;
        }
        FluidStack fluid = ClientFluidRendering.containedFluid(minecraft);
        if (!fluid.isEmpty()) {
            PacketDistributor.sendToServer(SetRedstoneAdapterFilterPayload.fluid(adapter.getTileEntity().getBlockPos(), fluid));
        } else {
            ChemicalStack chemical = ClientChemicalRendering.containedChemical(carried);
            if (chemical.isEmpty()) {
                return;
            }
            PacketDistributor.sendToServer(SetRedstoneAdapterFilterPayload.chemical(adapter.getTileEntity().getBlockPos(), chemical));
        }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(MekanismSounds.BEEP_ON.get(), 1.0F, 1.0F));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return;
        }
        Screen screen = event.getScreen();
        if (!(screen instanceof GuiQIOItemViewer<?> viewer)) {
            return;
        }
        double mouseX = event.getMouseX();
        double mouseY = event.getMouseY();
        int relX = (int) mouseX - viewer.getGuiLeft();
        int relY = (int) mouseY - viewer.getGuiTop();
        int slotsX = MekanismConfig.client.qioItemViewerSlotsX.get();
        int slotsY = MekanismConfig.client.qioItemViewerSlotsY.get();
        // Native QIO slot clicks happen on release. Only intercept right-release over the item grid.
        boolean overGrid = relX >= 7 && relX < 7 + slotsX * 18 + 18
                && relY >= QIOItemViewerContainer.SLOTS_START_Y
                && relY < QIOItemViewerContainer.SLOTS_START_Y + slotsY * 18;
        if (!overGrid || Screen.hasShiftDown() || viewer.currentlyQuickCrafting()
                || viewer.getWindowHovering(mouseX, mouseY) != null) {
            return;
        }
        ItemStack carried = ClientFluidRendering.carriedFluidContainer(Minecraft.getInstance());
        if (carried.isEmpty() || ClientFluidRendering.containedFluid(Minecraft.getInstance()).isEmpty()) {
            ChemicalStack chemical = ClientChemicalRendering.containedChemical(carried);
            if (!carried.isEmpty() && !chemical.isEmpty()) {
                PacketDistributor.sendToServer(DepositChemicalPayload.INSTANCE);
                event.setCanceled(true);
                return;
            }
            // Left click and ordinary right click keep their native QIO item behaviour.
            return;
        }
        PacketDistributor.sendToServer(DepositFluidPayload.INSTANCE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRenderPost(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof GuiQIOItemViewer<?> viewer)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        long gameTime = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (lastScreen != screen || lastRequestTick == Long.MIN_VALUE || gameTime - lastRequestTick >= 5L || gameTime < lastRequestTick) {
            lastScreen = screen;
            lastRequestTick = gameTime;
            PacketDistributor.sendToServer(RequestFluidStatePayload.INSTANCE);
            PacketDistributor.sendToServer(RequestChemicalStatePayload.INSTANCE);
        }
        if (ClientFluidRendering.isMouseOver(viewer, event.getMouseX(), event.getMouseY())) {
            ItemStack carried = ClientFluidRendering.carriedFluidContainer(minecraft);
            ChemicalStack chemical = ClientChemicalRendering.containedChemical(carried);
            if (!chemical.isEmpty()) {
                ClientChemicalRendering.renderDashboardHint(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), chemical);
            } else {
                ClientFluidRendering.renderContainerHint(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(),
                        ClientFluidRendering.HintContext.DASHBOARD);
            }
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientFluidState.clear();
        ClientChemicalState.clear();
        lastScreen = null;
        lastRequestTick = Long.MIN_VALUE;
    }

    @SubscribeEvent
    public static void onScreenClosed(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof GuiQIOItemViewer<?>) {
            ClientFluidState.clear();
            ClientChemicalState.clear();
            lastScreen = null;
            lastRequestTick = Long.MIN_VALUE;
        }
    }
}
