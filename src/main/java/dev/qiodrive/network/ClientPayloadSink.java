package dev.qiodrive.network;

/** Replaced/linked only on the physical client by {@link ClientPayloadBridge}'s lambda. */
final class ClientPayloadSink {
    private ClientPayloadSink() {
    }

    static void accept(FluidStatePayload payload) {
        dev.qiodrive.client.ClientFluidState.accept(payload.snapshot());
    }

    static void acceptFilters(FluidFiltersSyncPayload payload) {
        dev.qiodrive.client.ClientPortFilters.accept(payload.pos(), payload.snapshot());
    }

    static void acceptChemicalState(ChemicalStatePayload payload) {
        dev.qiodrive.client.ClientChemicalState.accept(payload.snapshot());
    }

    static void acceptChemicalFilters(ChemicalFiltersSyncPayload payload) {
        dev.qiodrive.client.ClientPortFilters.acceptChemicals(payload.pos(), payload.snapshot());
    }
}
