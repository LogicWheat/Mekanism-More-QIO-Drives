package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.qio.DashboardFluidServer;
import dev.qiofluiddrive.port.PortFilterServer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(FluidStatePayload.TYPE, FluidStatePayload.STREAM_CODEC, ClientPayloadBridge::handleFluidState)
                .playToClient(FluidFiltersSyncPayload.TYPE, FluidFiltersSyncPayload.STREAM_CODEC, ClientPayloadBridge::handleFluidFilters)
                .playToServer(RequestFluidStatePayload.TYPE, RequestFluidStatePayload.STREAM_CODEC, DashboardFluidServer::handleRequest)
                .playToServer(DepositFluidPayload.TYPE, DepositFluidPayload.STREAM_CODEC, DashboardFluidServer::handleDeposit)
                .playToServer(TakeFluidPayload.TYPE, TakeFluidPayload.STREAM_CODEC, DashboardFluidServer::handleTakeFluid)
                .playToServer(RequestFluidFiltersPayload.TYPE, RequestFluidFiltersPayload.STREAM_CODEC, PortFilterServer::handleRequest)
                .playToServer(ApplyFluidFilterActionPayload.TYPE, ApplyFluidFilterActionPayload.STREAM_CODEC, PortFilterServer::handleAction)
                .playToServer(MarkItemFilterPayload.TYPE, MarkItemFilterPayload.STREAM_CODEC, PortFilterServer::handleMarkItem);
    }
}
