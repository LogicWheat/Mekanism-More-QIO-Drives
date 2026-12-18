package dev.qiofluiddrive.client;

import dev.qiofluiddrive.qio.ChemicalFrequencySnapshot;

/** Latest server snapshot for chemical entries in the QIO dashboard grid. */
public final class ClientChemicalState {
    private static volatile ChemicalFrequencySnapshot snapshot = ChemicalFrequencySnapshot.EMPTY;

    private ClientChemicalState() {
    }

    public static void accept(ChemicalFrequencySnapshot newSnapshot) {
        snapshot = newSnapshot == null ? ChemicalFrequencySnapshot.EMPTY : newSnapshot;
    }

    public static ChemicalFrequencySnapshot get() {
        return snapshot;
    }

    public static void clear() {
        snapshot = ChemicalFrequencySnapshot.EMPTY;
    }
}
