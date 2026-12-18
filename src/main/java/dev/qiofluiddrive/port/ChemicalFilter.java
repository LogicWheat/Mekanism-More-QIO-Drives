package dev.qiofluiddrive.port;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One inclusion filter for importer/exporter chemical transfer. */
public record ChemicalFilter(ChemicalStack chemical, boolean enabled) {
    public static final int MAX_FILTERS = 64;

    public static final Codec<ChemicalFilter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ChemicalStack.CODEC.fieldOf("chemical").forGetter(ChemicalFilter::chemical),
            Codec.BOOL.optionalFieldOf("enabled", true).forGetter(ChemicalFilter::enabled)
    ).apply(instance, ChemicalFilter::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalFilter> STREAM_CODEC = StreamCodec.composite(
            ChemicalStack.STREAM_CODEC, ChemicalFilter::chemical,
            ByteBufCodecs.BOOL, ChemicalFilter::enabled,
            ChemicalFilter::new);

    public ChemicalFilter {
        chemical = normalize(chemical);
    }

    /** Filters store a 1 mB identity; the amount never participates in matching. */
    public static ChemicalStack normalize(ChemicalStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        return new ChemicalStack(stack.getChemicalHolder(), 1);
    }

    public Holder<Chemical> key() {
        return chemical.getChemicalHolder();
    }

    public boolean matches(ChemicalStack candidate) {
        return !chemical.isEmpty() && !candidate.isEmpty()
                && chemical.getChemicalHolder().equals(candidate.getChemicalHolder());
    }

    public ChemicalFilter withEnabled(boolean value) {
        return new ChemicalFilter(chemical, value);
    }
}
