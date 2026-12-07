package com.debrishunter.mixin;

import com.debrishunter.features.Xray;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BlockModelRenderer.class)
public abstract class BlockModelRendererMixin {
    /** Xray: don't draw blocks that aren't on the list. */
    @Inject(method = {"renderSmooth", "renderFlat"}, at = @At("HEAD"), cancellable = true)
    private void debrishunter$xrayHide(BlockRenderView world, List<BlockModelPart> parts, BlockState state, BlockPos pos,
                                       MatrixStack matrices, VertexConsumer vertexConsumer, boolean cull, int overlay, CallbackInfo ci) {
        if (Xray.active && !Xray.isVisible(state)) ci.cancel();
    }

    /** Xray: draw every face of the blocks we want to see. */
    @ModifyReturnValue(method = "shouldDrawFace", at = @At("RETURN"))
    private static boolean debrishunter$xrayFaces(boolean original, BlockRenderView world, BlockState state, boolean cull, Direction side, BlockPos pos) {
        if (Xray.active && Xray.isVisible(state)) return true;
        return original;
    }
}
