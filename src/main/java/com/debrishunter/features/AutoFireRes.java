package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Uses fire resistance potions if you have them. No potions = does nothing. */
public final class AutoFireRes {
    private static boolean drinking;
    private static int ticks;
    private static int prevSlot = -1;
    private static int cooldown;

    private AutoFireRes() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;
        if (cooldown > 0) { cooldown--; return; }

        if (drinking) {
            ticks++;
            if (hasEnough(mc, cfg) || ticks > 50 || !isFireRes(mc.player.getMainHandStack()) || !cfg.autoFireRes) stop(mc);
            else mc.options.useKey.setPressed(true);
            return;
        }

        if (!cfg.autoFireRes || mc.currentScreen != null) return;
        if (Util.busy != null && !"fireres".equals(Util.busy)) return;
        if (hasEnough(mc, cfg)) return;
        if (!cfg.fireResAlways && !mc.player.isOnFire() && !mc.player.isInLava()) return;

        int slot = -1;
        for (int i = 0; i < 9; i++) if (isFireRes(mc.player.getInventory().getStack(i))) { slot = i; break; }
        if (slot == -1) {
            for (int i = 9; i < 36; i++) {
                if (isFireRes(mc.player.getInventory().getStack(i))) {
                    Util.swap(mc, i, mc.player.getInventory().getSelectedSlot());
                    cooldown = 2;
                    return;
                }
            }
            return; // no potions -> carry on as normal
        }

        prevSlot = mc.player.getInventory().getSelectedSlot();
        Util.selectHotbar(mc, slot);
        ItemStack stack = mc.player.getInventory().getStack(slot);

        if (stack.isOf(Items.POTION)) {
            drinking = true;
            ticks = 0;
            Util.busy = "fireres";
            mc.options.useKey.setPressed(true);
        } else {
            // Splash / lingering: look down and throw at your feet
            float oldPitch = mc.player.getPitch();
            mc.player.setPitch(90f);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.setPitch(oldPitch);
            Util.selectHotbar(mc, prevSlot);
            prevSlot = -1;
            cooldown = 20;
        }
    }

    private static void stop(MinecraftClient mc) {
        mc.options.useKey.setPressed(false);
        drinking = false;
        if (prevSlot != -1) Util.selectHotbar(mc, prevSlot);
        prevSlot = -1;
        if ("fireres".equals(Util.busy)) Util.busy = null;
        cooldown = 10;
    }

    private static boolean hasEnough(MinecraftClient mc, Config cfg) {
        StatusEffectInstance e = mc.player.getStatusEffect(StatusEffects.FIRE_RESISTANCE);
        return e != null && (e.isInfinite() || e.getDuration() > cfg.fireResRefreshSeconds * 20);
    }

    private static boolean isFireRes(ItemStack s) {
        if (!(s.isOf(Items.POTION) || s.isOf(Items.SPLASH_POTION) || s.isOf(Items.LINGERING_POTION))) return false;
        PotionContentsComponent c = s.get(DataComponentTypes.POTION_CONTENTS);
        if (c == null) return false;
        for (StatusEffectInstance e : c.getEffects()) {
            if (e.getEffectType().value() == StatusEffects.FIRE_RESISTANCE.value()) return true;
        }
        return false;
    }
}
