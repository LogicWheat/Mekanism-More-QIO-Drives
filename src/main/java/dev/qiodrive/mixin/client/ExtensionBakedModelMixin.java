package dev.qiodrive.mixin.client;

import dev.qiodrive.client.QIOFluidModelCache;
import dev.qiodrive.qio.FluidDriveModelProperties;
import java.util.ArrayList;
import java.util.List;
import mekanism.client.model.BaseModelCache.JSONModelData;
import mekanism.client.model.baked.DriveArrayBakedModel;
import mekanism.client.model.baked.ExtensionBakedModel;
import mekanism.client.render.lib.Quad;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.common.block.attribute.Attribute;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Appends copper (fluid drives) and osmium (chemical drives) casing quads for
 * slots flagged by our synced masks, after Mekanism's cached native quads.
 */
@Mixin(value = ExtensionBakedModel.class, remap = false)
public abstract class ExtensionBakedModelMixin {
    @Unique
    private static final float[][] qioDrives$PLACEMENTS = {
            {0, 6F / 16}, {-2F / 16, 6F / 16}, {-4F / 16, 6F / 16}, {-7F / 16, 6F / 16}, {-9F / 16, 6F / 16}, {-11F / 16, 6F / 16},
            {0, 0}, {-2F / 16, 0}, {-4F / 16, 0}, {-7F / 16, 0}, {-9F / 16, 0}, {-11F / 16, 0}
    };

    @Inject(
            method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private void qioDrives$appendCustomDrives(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
            ModelData data, @Nullable RenderType renderType, CallbackInfoReturnable<List<BakedQuad>> cir) {
        if (!((Object) this instanceof DriveArrayBakedModel) || state == null || side != null) {
            return;
        }
        List<BakedQuad> original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        List<BakedQuad> result = new ArrayList<>(original);
        boolean added = qioDrives$appendMask(result, state, side, rand, renderType, data,
                FluidDriveModelProperties.FLUID_DRIVE_MASK, FluidDriveModelProperties.FLUID_DRIVE_STATUS,
                QIOFluidModelCache.INSTANCE.COPPER_DRIVES, QIOFluidModelCache.INSTANCE.FLUID_EXTRAS_DRIVES);
        added |= qioDrives$appendMask(result, state, side, rand, renderType, data,
                FluidDriveModelProperties.CHEMICAL_DRIVE_MASK, FluidDriveModelProperties.CHEMICAL_DRIVE_STATUS,
                QIOFluidModelCache.INSTANCE.OSMIUM_DRIVES, QIOFluidModelCache.INSTANCE.CHEMICAL_EXTRAS_DRIVES);
        added |= qioDrives$appendMask(result, state, side, rand, renderType, data,
                FluidDriveModelProperties.RADIOACTIVE_DRIVE_MASK, FluidDriveModelProperties.RADIOACTIVE_DRIVE_STATUS,
                QIOFluidModelCache.INSTANCE.RADIOACTIVE_DRIVES, QIOFluidModelCache.INSTANCE.RADIOACTIVE_EXTRAS_DRIVES);
        if (added) {
            cir.setReturnValue(result);
        }
    }

    @Unique
    private static boolean qioDrives$appendMask(List<BakedQuad> result, BlockState state, @Nullable Direction side,
            RandomSource rand, @Nullable RenderType renderType, ModelData data,
            net.neoforged.neoforge.client.model.data.ModelProperty<byte[]> maskProperty,
            net.neoforged.neoforge.client.model.data.ModelProperty<byte[]> statusProperty,
            JSONModelData[] baseModels, JSONModelData[][] extrasModels) {
        byte[] mask = data.get(maskProperty);
        byte[] statuses = data.get(statusProperty);
        if (mask == null || statuses == null) {
            return false;
        }
        boolean any = false;
        for (byte b : mask) {
            if (b != 0) {
                any = true;
                break;
            }
        }
        if (!any) {
            return false;
        }
        QuadTransformation rotation = QuadTransformation.rotate(Attribute.getFacing(state));
        boolean added = false;
        for (int i = 0; i < Math.min(mask.length, qioDrives$PLACEMENTS.length); i++) {
            int tierCode = mask[i] & 0xFF;
            if (tierCode == 0) {
                continue;
            }
            JSONModelData[] models;
            if (tierCode >= 1 && tierCode <= 4) {
                models = baseModels;
            } else if (tierCode >= 5 && tierCode <= 8) {
                models = extrasModels[tierCode - 5];
            } else {
                continue;
            }
            int statusIndex = statuses.length > i ? statuses[i] & 0xFF : 0;
            if (statusIndex <= 0 || statusIndex >= models.length) {
                continue;
            }
            JSONModelData model = models[statusIndex];
            if (model == null || model.getBakedModel() == null) {
                continue;
            }
            float[] translation = qioDrives$PLACEMENTS[i];
            QuadTransformation transformation = QuadTransformation.translate(translation[0], translation[1], 0);
            for (BakedQuad bakedQuad : model.getQuads(state, side, rand, ModelData.EMPTY, renderType)) {
                Quad quad = new Quad(bakedQuad);
                if (quad.transform(transformation, rotation)) {
                    result.add(quad.bake());
                } else {
                    result.add(bakedQuad);
                }
                added = true;
            }
        }
        return added;
    }
}
