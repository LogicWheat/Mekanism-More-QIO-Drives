package dev.qiofluiddrive.redstone;

import dev.qiofluiddrive.network.SetRedstoneAdapterFilterPayload;
import dev.qiofluiddrive.storage.FluidKey;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.tile.qio.TileEntityQIORedstoneAdapter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server-authoritative validation for fluid/chemical filter drops onto the redstone adapter. */
public final class RedstoneAdapterServer {
    private RedstoneAdapterServer() {
    }

    public static void handleSetFilter(SetRedstoneAdapterFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof MekanismTileContainer<?> menu)
                    || !(menu.getTileEntity() instanceof TileEntityQIORedstoneAdapter adapter)
                    || !adapter.getBlockPos().equals(payload.pos()) || !menu.stillValid(player)) {
                return;
            }
            ItemStack display;
            if (payload.kind() == SetRedstoneAdapterFilterPayload.KIND_FLUID) {
                if (payload.fluid().isEmpty()) {
                    return;
                }
                display = RedstoneAdapterFilterDisplay.forFluid(FluidKey.of(payload.fluid()));
            } else if (payload.kind() == SetRedstoneAdapterFilterPayload.KIND_CHEMICAL) {
                ChemicalStack chemical = payload.chemical();
                if (chemical.isEmpty()) {
                    return;
                }
                display = RedstoneAdapterFilterDisplay.forChemical(chemical.getChemicalHolder());
            } else {
                return;
            }
            adapter.handleStackChange(display);
        });
    }
}
