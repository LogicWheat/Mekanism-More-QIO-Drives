package dev.qiofluiddrive.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.fluids.FluidStack;

/** One stored fluid type and its exact long amount in mB. */
public record StoredFluid(FluidKey key, long amount) {

    public static final Codec<StoredFluid> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FluidKey.CODEC.fieldOf("fluid").forGetter(StoredFluid::key),
            Codec.LONG.fieldOf("amount").forGetter(StoredFluid::amount)
    ).apply(instance, StoredFluid::new));

    public StoredFluid {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stored fluid amount must be positive");
        }
    }

    /** A stack carrying the identity and components; its int amount is clamped for display only. */
    public FluidStack displayStack() {
        long clamped = Math.min(amount, Integer.MAX_VALUE);
        return new FluidStack(key.fluid(), (int) Math.max(1, clamped), key.components());
    }
}
