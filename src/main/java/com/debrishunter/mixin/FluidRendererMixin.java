package com.debrishunter.mixin;

import com.debrishunter.features.Xray;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.FluidRenderer;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidRenderer.class)
public abstract class FluidRendererMixin {
    /** Xray: hide lava/water so you can see through. */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void debrishunter$hideFluids(BlockRenderView world, BlockPos pos, VertexConsumer vertexConsumer,
                                         BlockState blockState, FluidState fluidState, CallbackInfo ci) {
        if (Xray.hideLiquids()) ci.cancel();
    }
}
