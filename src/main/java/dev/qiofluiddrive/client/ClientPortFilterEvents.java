package dev.qiofluiddrive.client;

import dev.qiofluiddrive.QIOFluidDrive;
import mekanism.client.gui.qio.GuiQIOFilterHandler;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Keeps client fluid-filter snapshots fresh while an importer/exporter screen is
 * open and clears them on logout. Without this refresh, a newly joined client
 * has no synced fluid filters even though the server persisted them, so saved
 * rows appear to vanish after restarting the game.
 */
@EventBusSubscriber(modid = QIOFluidDrive.MOD_ID, value = Dist.CLIENT)
public final class ClientPortFilterEvents {
    private static int ticks;

    private ClientPortFilterEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().screen instanceof GuiQIOFilterHandler<?> gui) {
            if (++ticks >= 20) {
                ticks = 0;
                ClientPortFilters.request(gui.getTileEntity().getBlockPos());
            }
        } else {
            ticks = 0;
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ticks = 0;
        ClientPortFilters.clearAll();
    }
}
