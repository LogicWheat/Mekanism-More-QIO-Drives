package dev.qiofluiddrive.client;

import dev.qiofluiddrive.network.ApplyFluidFilterActionPayload;
import dev.qiofluiddrive.network.MarkItemFilterPayload;
import dev.qiofluiddrive.network.RequestFluidFiltersPayload;
import dev.qiofluiddrive.port.FluidFilter;
import dev.qiofluiddrive.port.FluidFilterSnapshot;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client-side filter snapshots and server requests for currently open port screens. */
public final class ClientPortFilters {
    private static final Map<BlockPos, FluidFilterSnapshot> SNAPSHOTS = new HashMap<>();

    private ClientPortFilters() {
    }

    public static void accept(BlockPos pos, FluidFilterSnapshot snapshot) {
        SNAPSHOTS.put(pos.immutable(), snapshot == null ? FluidFilterSnapshot.EMPTY : snapshot);
    }

    public static FluidFilterSnapshot get(BlockPos pos) {
        return SNAPSHOTS.getOrDefault(pos, FluidFilterSnapshot.EMPTY);
    }

    public static void clearAll() {
        SNAPSHOTS.clear();
    }

    public static void request(BlockPos pos) {
        PacketDistributor.sendToServer(new RequestFluidFiltersPayload(pos));
    }

    public static void addFluid(BlockPos pos, FluidStack fluid) {
        FluidStack normalized = FluidFilter.normalize(fluid);
        if (!normalized.isEmpty()) {
            PacketDistributor.sendToServer(ApplyFluidFilterActionPayload.add(pos, normalized));
        }
    }

    public static void setFluid(BlockPos pos, int index, FluidStack fluid) {
        FluidStack normalized = FluidFilter.normalize(fluid);
        if (!normalized.isEmpty()) {
            PacketDistributor.sendToServer(ApplyFluidFilterActionPayload.set(pos, index, normalized));
        }
    }

    public static void remove(BlockPos pos, int index) {
        PacketDistributor.sendToServer(ApplyFluidFilterActionPayload.remove(pos, index));
    }

    public static void toggle(BlockPos pos, int index) {
        PacketDistributor.sendToServer(ApplyFluidFilterActionPayload.toggle(pos, index));
    }

    public static void markItem(BlockPos pos, ItemStack stack) {
        if (!stack.isEmpty()) {
            PacketDistributor.sendToServer(new MarkItemFilterPayload(pos, stack.copyWithCount(1)));
        }
    }
}
