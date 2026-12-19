package dev.qiofluiddrive.client;

import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** Plays the same UI feedback as Mekanism's native filter slots. */
public final class ClientFilterSounds {
    private ClientFilterSounds() {
    }

    /** Native filter ghost slot accept sound: vanilla button click at pitch 1.0, volume 0.25. */
    public static void playFilterSlotClick() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F));
    }

    /** Native QIO redstone adapter ghost slot accept sound: Mekanism's BEEP_ON easter egg. */
    public static void playRedstoneAdapterAccept() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(MekanismSounds.BEEP_ON.get(), 1.0F, 1.0F));
    }
}
