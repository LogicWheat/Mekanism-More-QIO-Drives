package dev.qiofluiddrive.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.Objects;

/**
 * A fluid identity: the fluid plus its data component patch, excluding amount.
 * Amounts are stored separately as {@code long}s because supermassive drives
 * hold far more than a {@link FluidStack}'s integer amount can represent.
 */
public record FluidKey(Holder<Fluid> fluid, DataComponentPatch components) {

    public static final Codec<FluidKey> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").forGetter(FluidKey::fluid),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidKey::components)
    ).apply(instance, FluidKey::new));

    public FluidKey {
        Objects.requireNonNull(fluid, "fluid");
        Objects.requireNonNull(components, "components");
    }

    public static FluidKey of(FluidStack stack) {
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot create a fluid key from an empty stack");
        }
        return new FluidKey(stack.getFluidHolder(), stack.getComponentsPatch());
    }

    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && stack.is(fluid) && components.equals(stack.getComponentsPatch());
    }

    /** Returns a one-millibucket identity stack suitable for icons and tooltips. */
    public FluidStack createStack() {
        return new FluidStack(fluid, 1, components);
    }
}
