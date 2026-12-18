package dev.qiofluiddrive.network;

/** Replaced/linked only on the physical client by {@link ClientPayloadBridge}'s lambda. */
final class ClientPayloadSink {
    private ClientPayloadSink() {
    }

    static void accept(FluidStatePayload payload) {
        dev.qiofluiddrive.client.ClientFluidState.accept(payload.snapshot());
    }

    static void acceptFilters(FluidFiltersSyncPayload payload) {
        dev.qiofluiddrive.client.ClientPortFilters.accept(payload.pos(), payload.snapshot());
    }

    static void acceptChemicalState(ChemicalStatePayload payload) {
        dev.qiofluiddrive.client.ClientChemicalState.accept(payload.snapshot());
    }

    static void acceptChemicalFilters(ChemicalFiltersSyncPayload payload) {
        dev.qiofluiddrive.client.ClientPortFilters.acceptChemicals(payload.pos(), payload.snapshot());
    }
}
