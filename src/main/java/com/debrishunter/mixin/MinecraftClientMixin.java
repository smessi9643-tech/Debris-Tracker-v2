package com.debrishunter.mixin;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    /** Player ESP: makes other players glow (visible through walls). */
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void debrishunter$esp(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Config.INSTANCE.playerEsp && entity instanceof PlayerEntity
            && entity != ((MinecraftClient) (Object) this).player) {
            cir.setReturnValue(true);
        }
    }
}
