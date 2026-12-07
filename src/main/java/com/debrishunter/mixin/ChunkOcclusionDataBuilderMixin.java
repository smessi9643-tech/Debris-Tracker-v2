package com.debrishunter.mixin;

import com.debrishunter.features.Xray;
import net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkOcclusionDataBuilder.class)
public abstract class ChunkOcclusionDataBuilderMixin {
    /** Xray: don't let hidden blocks cull chunks behind them. */
    @Inject(method = "markClosed", at = @At("HEAD"), cancellable = true)
    private void debrishunter$xray(BlockPos pos, CallbackInfo ci) {
        if (Xray.active) ci.cancel();
    }
}
