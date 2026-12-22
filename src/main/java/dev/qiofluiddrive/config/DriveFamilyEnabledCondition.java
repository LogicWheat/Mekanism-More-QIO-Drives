package dev.qiofluiddrive.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.conditions.ICondition;

/** Recipe condition matching the {@code drives.enable*Drives} switches in {@link QIODrivesConfig}. */
public record DriveFamilyEnabledCondition(String family) implements ICondition {
    public static final MapCodec<DriveFamilyEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("family").forGetter(DriveFamilyEnabledCondition::family)
    ).apply(instance, DriveFamilyEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return QIODrivesConfig.isFamilyEnabled(family);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
