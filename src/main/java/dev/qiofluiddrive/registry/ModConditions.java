package dev.qiofluiddrive.registry;

import com.mojang.serialization.MapCodec;
import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.config.DriveFamilyEnabledCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModConditions {
    private ModConditions() {
    }

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, QIOFluidDrive.NAMESPACE);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<DriveFamilyEnabledCondition>> FAMILY_ENABLED =
            CONDITION_CODECS.register("family_enabled", () -> DriveFamilyEnabledCondition.CODEC);
}
