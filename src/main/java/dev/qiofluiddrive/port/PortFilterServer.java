package dev.qiofluiddrive.port;

import dev.qiofluiddrive.network.ApplyFluidFilterActionPayload;
import dev.qiofluiddrive.network.FluidFiltersSyncPayload;
import dev.qiofluiddrive.network.MarkItemFilterPayload;
import dev.qiofluiddrive.network.RequestFluidFiltersPayload;
import dev.qiofluiddrive.network.ApplyChemicalFilterActionPayload;
import dev.qiofluiddrive.network.ChemicalFiltersSyncPayload;
import mekanism.api.chemical.ChemicalStack;
import java.util.ArrayList;
import java.util.List;
import mekanism.common.content.qio.filter.QIOItemStackFilter;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/** Server-authoritative mutations of port fluid filters, validated against the open menu. */
public final class PortFilterServer {
    private static final int MAX_ITEM_FILTERS = 256;

    private PortFilterServer() {
    }

    @Nullable
    private static TileEntityQIOFilterHandler resolve(ServerPlayer player, BlockPos pos) {
        if (!(player.containerMenu instanceof MekanismTileContainer<?> menu)) {
            return null;
        }
        if (!(menu.getTileEntity() instanceof TileEntityQIOFilterHandler tile)) {
            return null;
        }
        if (!tile.getBlockPos().equals(pos) || !menu.stillValid(player)) {
            return null;
        }
        return tile;
    }

    public static void sync(ServerPlayer player, TileEntityQIOFilterHandler tile) {
        FluidFilterHolder holder = (FluidFilterHolder) tile;
        PacketDistributor.sendToPlayer(player,
                new FluidFiltersSyncPayload(tile.getBlockPos(), new FluidFilterSnapshot(holder.qioFluidDrive$getFluidFilters())));
        ChemicalFilterHolder chemicalHolder = (ChemicalFilterHolder) tile;
        PacketDistributor.sendToPlayer(player,
                new ChemicalFiltersSyncPayload(tile.getBlockPos(), new ChemicalFilterSnapshot(chemicalHolder.qioDrives$getChemicalFilters())));
    }

    public static void handleRequest(RequestFluidFiltersPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                TileEntityQIOFilterHandler tile = resolve(player, payload.pos());
                if (tile != null) {
                    sync(player, tile);
                }
            }
        });
    }

    public static void handleAction(ApplyFluidFilterActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            TileEntityQIOFilterHandler tile = resolve(player, payload.pos());
            if (tile == null) {
                return;
            }
            FluidFilterHolder holder = (FluidFilterHolder) tile;
            List<FluidFilter> filters = new ArrayList<>(holder.qioFluidDrive$getFluidFilters());
            int action = payload.action();
            if (action < 0 || action >= FluidPortActions.values().length) {
                return;
            }
            switch (FluidPortActions.values()[action]) {
                case ADD -> {
                    FluidStack normalized = FluidFilter.normalize(payload.fluid());
                    if (normalized.isEmpty()) {
                        return;
                    }
                    FluidFilter filter = new FluidFilter(normalized, true);
                    int existing = -1;
                    for (int i = 0; i < filters.size(); i++) {
                        if (filters.get(i).key().equals(filter.key())) {
                            existing = i;
                            break;
                        }
                    }
                    if (existing >= 0) {
                        filters.set(existing, filters.get(existing).withEnabled(true));
                    } else if (filters.size() < FluidFilter.MAX_FILTERS) {
                        filters.add(filter);
                    } else {
                        player.displayClientMessage(Component.translatable("message.qio_drives.filter_full")
                                .withStyle(ChatFormatting.RED), true);
                        return;
                    }
                }
                case REMOVE -> {
                    if (payload.index() < 0 || payload.index() >= filters.size()) {
                        return;
                    }
                    filters.remove(payload.index());
                }
                case SET -> {
                    if (payload.index() < 0 || payload.index() >= filters.size()) {
                        return;
                    }
                    FluidStack normalized = FluidFilter.normalize(payload.fluid());
                    if (normalized.isEmpty()) {
                        return;
                    }
                    filters.set(payload.index(), new FluidFilter(normalized, true));
                }
                case TOGGLE -> {
                    if (payload.index() < 0 || payload.index() >= filters.size()) {
                        return;
                    }
                    FluidFilter old = filters.get(payload.index());
                    filters.set(payload.index(), old.withEnabled(!old.enabled()));
                }
                case CLEAR -> filters.clear();
            }
            holder.qioFluidDrive$setFluidFilters(filters);
            tile.markForSave();
            sync(player, tile);
        });
    }

    public static void handleMarkItem(MarkItemFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            TileEntityQIOFilterHandler tile = resolve(player, payload.pos());
            ItemStack carried = payload.stack();
            if (tile == null || carried.isEmpty()) {
                return;
            }
            if (tile.getFilterManager().getFilters().size() >= MAX_ITEM_FILTERS) {
                player.displayClientMessage(Component.translatable("message.qio_drives.filter_full")
                        .withStyle(ChatFormatting.RED), true);
                return;
            }
            QIOItemStackFilter filter = new QIOItemStackFilter();
            filter.setItemStack(carried.copyWithCount(1));
            filter.setEnabled(true);
            tile.getFilterManager().tryAddFilter(filter, true);
            tile.markForSave();
            player.displayClientMessage(Component.translatable("message.qio_drives.item_filter_added",
                    carried.getHoverName()).withStyle(ChatFormatting.GRAY), true);
            sync(player, tile);
        });
    }

    public static void handleChemicalAction(ApplyChemicalFilterActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            TileEntityQIOFilterHandler tile = resolve(player, payload.pos());
            if (tile == null) {
                return;
            }
            ChemicalFilterHolder holder = (ChemicalFilterHolder) tile;
            List<ChemicalFilter> filters = new ArrayList<>(holder.qioDrives$getChemicalFilters());
            int action = payload.action();
            if (action < 0 || action >= FluidPortActions.values().length) {
                return;
            }
            switch (FluidPortActions.values()[action]) {
                case ADD -> {
                    ChemicalStack normalized = ChemicalFilter.normalize(payload.chemical());
                    if (normalized.isEmpty()) {
                        return;
                    }
                    ChemicalFilter filter = new ChemicalFilter(normalized, true);
                    int existing = -1;
                    for (int i = 0; i < filters.size(); i++) {
                        if (filters.get(i).key().equals(filter.key())) {
                            existing = i;
                            break;
                        }
                    }
                    if (existing >= 0) {
                        filters.set(existing, filters.get(existing).withEnabled(true));
                    } else if (filters.size() < ChemicalFilter.MAX_FILTERS) {
                        filters.add(filter);
                    } else {
                        player.displayClientMessage(Component.translatable("message.qio_drives.filter_full")
                                .withStyle(ChatFormatting.RED), true);
                        return;
                    }
                }
                case REMOVE -> {
                    if (payload.index() < 0 || payload.index() >= filters.size()) {
                        return;
                    }
                    filters.remove(payload.index());
                }
                case SET -> {
                    if (payload.index() < 0 || payload.index() >= filters.size()) {
                        return;
                    }
                    ChemicalStack normalized = ChemicalFilter.normalize(payload.chemical());
                    if (normalized.isEmpty()) {
                        return;
                    }
                    filters.set(payload.index(), new ChemicalFilter(normalized, true));
                }
                case TOGGLE -> {
                    if (payload.index() < 0 || payload.index() >= filters.size()) {
                        return;
                    }
                    ChemicalFilter old = filters.get(payload.index());
                    filters.set(payload.index(), old.withEnabled(!old.enabled()));
                }
                case CLEAR -> filters.clear();
            }
            holder.qioDrives$setChemicalFilters(filters);
            tile.markForSave();
            sync(player, tile);
        });
    }
}
