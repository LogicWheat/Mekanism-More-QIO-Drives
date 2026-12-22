package dev.qiodrive.client;

import dev.qiodrive.QIODrive;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = QIODrive.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModelEvents {
    private ClientModelEvents() {
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        QIOFluidModelCache.INSTANCE.onRegisterAdditional(event);
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        QIOFluidModelCache.INSTANCE.onBakingCompleted(event);
    }
}
