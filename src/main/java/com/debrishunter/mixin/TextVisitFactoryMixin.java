package com.debrishunter.mixin;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.TextVisitFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TextVisitFactory.class)
public abstract class TextVisitFactoryMixin {
    /** Name spoof: swaps your real name for the fake one everywhere text is drawn (only on your screen). */
    @ModifyArg(method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/text/TextVisitFactory;visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
            ordinal = 0),
        index = 0)
    private static String debrishunter$nameSpoof(String text) {
        Config cfg = Config.INSTANCE;
        if (!cfg.nameSpoof || text == null || cfg.fakeName.isEmpty()) return text;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null) return text;
        String real = mc.getSession().getUsername();
        return text.replace(real, cfg.fakeName);
    }
}
