package com.debrishunter.mixin;

import com.debrishunter.Config;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public abstract class PlayerListEntryMixin {
    @Shadow public abstract GameProfile getProfile();

    /** Skin spoof: shows a default skin for you (only on your screen). */
    @Inject(method = "getSkinTextures", at = @At("HEAD"), cancellable = true)
    private void debrishunter$skinSpoof(CallbackInfoReturnable<SkinTextures> cir) {
        if (Config.INSTANCE.skinSpoof
            && getProfile().name().equals(MinecraftClient.getInstance().getSession().getUsername())) {
            cir.setReturnValue(DefaultSkinHelper.getSkinTextures(getProfile()));
        }
    }
}
