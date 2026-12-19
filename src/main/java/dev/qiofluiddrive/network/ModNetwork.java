package dev.qiofluiddrive.network;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.qio.DashboardFluidServer;
import dev.qiofluiddrive.port.PortFilterServer;
import dev.qiofluiddrive.qio.DashboardChemicalServer;
import dev.qiofluiddrive.redstone.RedstoneAdapterServer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(FluidStatePayload.TYPE, FluidStatePayload.STREAM_CODEC, ClientPayloadBridge::handleFluidState)
                .playToClient(ChemicalStatePayload.TYPE, ChemicalStatePayload.STREAM_CODEC, ClientPayloadBridge::handleChemicalState)
                .playToClient(ChemicalFiltersSyncPayload.TYPE, ChemicalFiltersSyncPayload.STREAM_CODEC, ClientPayloadBridge::handleChemicalFilters)
                .playToClient(FluidFiltersSyncPayload.TYPE, FluidFiltersSyncPayload.STREAM_CODEC, ClientPayloadBridge::handleFluidFilters)
                .playToServer(RequestFluidStatePayload.TYPE, RequestFluidStatePayload.STREAM_CODEC, DashboardFluidServer::handleRequest)
                .playToServer(RequestChemicalStatePayload.TYPE, RequestChemicalStatePayload.STREAM_CODEC, DashboardChemicalServer::handleRequest)
                .playToServer(DepositFluidPayload.TYPE, DepositFluidPayload.STREAM_CODEC, DashboardFluidServer::handleDeposit)
                .playToServer(TakeFluidPayload.TYPE, TakeFluidPayload.STREAM_CODEC, DashboardFluidServer::handleTakeFluid)
                .playToServer(DepositChemicalPayload.TYPE, DepositChemicalPayload.STREAM_CODEC, DashboardChemicalServer::handleDeposit)
                .playToServer(TakeChemicalPayload.TYPE, TakeChemicalPayload.STREAM_CODEC, DashboardChemicalServer::handleTake)
                .playToServer(RequestFluidFiltersPayload.TYPE, RequestFluidFiltersPayload.STREAM_CODEC, PortFilterServer::handleRequest)
                .playToServer(ApplyFluidFilterActionPayload.TYPE, ApplyFluidFilterActionPayload.STREAM_CODEC, PortFilterServer::handleAction)
                .playToServer(ApplyChemicalFilterActionPayload.TYPE, ApplyChemicalFilterActionPayload.STREAM_CODEC, PortFilterServer::handleChemicalAction)
                .playToServer(MarkItemFilterPayload.TYPE, MarkItemFilterPayload.STREAM_CODEC, PortFilterServer::handleMarkItem)
                .playToServer(SetRedstoneAdapterFilterPayload.TYPE, SetRedstoneAdapterFilterPayload.STREAM_CODEC, RedstoneAdapterServer::handleSetFilter);
    }
}
