package dev.qiofluiddrive.mixin.client;

import dev.qiofluiddrive.client.QIOFluidModelCache;
import dev.qiofluiddrive.qio.FluidDriveModelProperties;
import java.util.ArrayList;
import java.util.List;
import mekanism.client.model.baked.DriveArrayBakedModel;
import mekanism.client.model.baked.ExtensionBakedModel;
import mekanism.client.render.lib.Quad;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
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
 * Appends copper-cased drive quads for slots flagged by our synced mask. We
 * inject after Mekanism's cached native quads so vanilla item drives continue
 * to render unchanged alongside fluid drives in the same array.
 */
@Mixin(value = ExtensionBakedModel.class, remap = false)
public abstract class ExtensionBakedModelMixin {
    @Unique
    private static final float[][] qioFluidDrive$PLACEMENTS = {
            {0, 6F / 16}, {-2F / 16, 6F / 16}, {-4F / 16, 6F / 16}, {-7F / 16, 6F / 16}, {-9F / 16, 6F / 16}, {-11F / 16, 6F / 16},
            {0, 0}, {-2F / 16, 0}, {-4F / 16, 0}, {-7F / 16, 0}, {-9F / 16, 0}, {-11F / 16, 0}
    };

    @Inject(
            method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private void qioFluidDrive$appendCopperDrives(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
            ModelData data, @Nullable RenderType renderType, CallbackInfoReturnable<List<BakedQuad>> cir) {
        if (!((Object) this instanceof DriveArrayBakedModel) || state == null || side != null) {
            return;
        }
        byte[] mask = data.get(FluidDriveModelProperties.FLUID_DRIVE_MASK);
        if (mask == null) {
            return;
        }
        boolean any = false;
        for (byte b : mask) {
            if (b != 0) {
                any = true;
                break;
            }
        }
        if (!any) {
            return;
        }
        byte[] statuses = data.get(FluidDriveModelProperties.FLUID_DRIVE_STATUS);
        List<BakedQuad> original = cir.getReturnValue();
        if (original == null || statuses == null) {
            return;
        }
        List<BakedQuad> result = new ArrayList<>(original);
        QuadTransformation rotation = QuadTransformation.rotate(Attribute.getFacing(state));
        boolean added = false;
        for (int i = 0; i < Math.min(mask.length, qioFluidDrive$PLACEMENTS.length); i++) {
            if (mask[i] == 0) {
                continue;
            }
            int statusIndex = statuses.length > i ? statuses[i] & 0xFF : 0;
            if (statusIndex <= 0 || statusIndex >= QIOFluidModelCache.INSTANCE.COPPER_DRIVES.length) {
                continue;
            }
            var copperModel = QIOFluidModelCache.INSTANCE.COPPER_DRIVES[statusIndex];
            if (copperModel == null || copperModel.getBakedModel() == null) {
                continue;
            }
            float[] translation = qioFluidDrive$PLACEMENTS[i];
            QuadTransformation transformation = QuadTransformation.translate(translation[0], translation[1], 0);
            for (BakedQuad bakedQuad : copperModel.getQuads(state, side, rand, ModelData.EMPTY, renderType)) {
                Quad quad = new Quad(bakedQuad);
                if (quad.transform(transformation, rotation)) {
                    result.add(quad.bake());
                } else {
                    result.add(bakedQuad);
                }
                added = true;
            }
        }
        if (added) {
            cir.setReturnValue(result);
        }
    }
}
