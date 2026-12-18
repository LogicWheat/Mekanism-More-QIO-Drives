package dev.qiofluiddrive.network;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Keeps the dedicated server from linking client-only rendering classes until a
 * clientbound payload is actually handled.
 */
final class ClientPayloadBridge {
    private ClientPayloadBridge() {
    }

    static void handleFluidState(FluidStatePayload payload, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> ClientPayloadSink.accept(payload));
        }
    }

    static void handleFluidFilters(FluidFiltersSyncPayload payload, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> ClientPayloadSink.acceptFilters(payload));
        }
    }

    static void handleChemicalState(ChemicalStatePayload payload, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> ClientPayloadSink.acceptChemicalState(payload));
        }
    }

    static void handleChemicalFilters(ChemicalFiltersSyncPayload payload, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> ClientPayloadSink.acceptChemicalFilters(payload));
        }
    }
}
