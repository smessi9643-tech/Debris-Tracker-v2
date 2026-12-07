package com.debrishunter.mixin;

import com.debrishunter.Config;
import com.debrishunter.features.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /** Mouse turns the freecam instead of your player. */
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void debrishunter$freecamLook(double dx, double dy, CallbackInfo ci) {
        if (Freecam.active && (Object) this == MinecraftClient.getInstance().player) {
            Freecam.turn(dx, dy);
            ci.cancel();
        }
    }

    /** Player ESP glow color. */
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void debrishunter$espColor(CallbackInfoReturnable<Integer> cir) {
        if (Config.INSTANCE.playerEsp && (Object) this instanceof PlayerEntity
            && (Object) this != MinecraftClient.getInstance().player) {
            cir.setReturnValue(Config.INSTANCE.playerEspColor & 0xFFFFFF);
        }
    }
}
