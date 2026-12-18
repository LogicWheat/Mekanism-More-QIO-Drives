package dev.qiofluiddrive.client;

import dev.qiofluiddrive.qio.FluidNetworkSnapshot;

/** Latest server snapshot for the fluid panel. Only touched on the physical client. */
public final class ClientFluidState {
    private static volatile FluidNetworkSnapshot snapshot = FluidNetworkSnapshot.EMPTY;

    private ClientFluidState() {
    }

    public static void accept(FluidNetworkSnapshot newSnapshot) {
        snapshot = newSnapshot == null ? FluidNetworkSnapshot.EMPTY : newSnapshot;
    }

    public static FluidNetworkSnapshot get() {
        return snapshot;
    }

    public static void clear() {
        snapshot = FluidNetworkSnapshot.EMPTY;
    }
}
