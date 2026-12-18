package dev.qiofluiddrive.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.Holder;

/** One stored chemical type and its exact long amount in mB. */
public record StoredChemical(Holder<Chemical> chemical, long amount) {
    public static final Codec<StoredChemical> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Chemical.HOLDER_CODEC.fieldOf("chemical").forGetter(StoredChemical::chemical),
            Codec.LONG.fieldOf("amount").forGetter(StoredChemical::amount)
    ).apply(instance, StoredChemical::new));

    public StoredChemical {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stored chemical amount must be positive");
        }
    }

    public ChemicalStack toStack() {
        return new ChemicalStack(chemical, amount);
    }

    public ChemicalStack identityStack() {
        return new ChemicalStack(chemical, 1);
    }
}
