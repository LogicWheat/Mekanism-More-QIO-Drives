package dev.qiofluiddrive.port;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.qiofluiddrive.storage.FluidKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.fluids.FluidStack;

/** One inclusion filter for an importer/exporter fluid transfer. */
public record FluidFilter(FluidStack fluid, boolean enabled) {
    public static final int MAX_FILTERS = 64;

    public static final Codec<FluidFilter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FluidStack.CODEC.fieldOf("fluid").forGetter(FluidFilter::fluid),
            Codec.BOOL.optionalFieldOf("enabled", true).forGetter(FluidFilter::enabled)
    ).apply(instance, FluidFilter::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidFilter> STREAM_CODEC = StreamCodec.composite(
            FluidStack.OPTIONAL_STREAM_CODEC, FluidFilter::fluid,
            ByteBufCodecs.BOOL, FluidFilter::enabled,
            FluidFilter::new);

    public FluidFilter {
        fluid = normalize(fluid);
    }

    /** Filters store a 1 mB identity; the amount never participates in matching. */
    public static FluidStack normalize(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(stack.getFluidHolder(), 1, stack.getComponentsPatch());
    }

    public FluidKey key() {
        return FluidKey.of(fluid);
    }

    public boolean matches(FluidStack candidate) {
        return !fluid.isEmpty() && !candidate.isEmpty() && key().matches(candidate);
    }

    public FluidFilter withEnabled(boolean value) {
        return new FluidFilter(fluid, value);
    }
}
