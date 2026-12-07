package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.Set;

/** Eats when you're at or below the set number of hunger bars (default 4). */
public final class AutoEat {
    private static final Set<Item> BAD = Set.of(Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO,
        Items.PUFFERFISH, Items.CHORUS_FRUIT, Items.SUSPICIOUS_STEW, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);

    private static boolean eating;
    private static int ticks;
    private static int prevSlot = -1;
    private static int startFood;

    private AutoEat() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;

        if (eating) {
            ticks++;
            boolean done = mc.player.getHungerManager().getFoodLevel() > startFood
                || ticks > 80 || !isFood(mc.player.getMainHandStack()) || !cfg.autoEat;
            if (done) stop(mc);
            else mc.options.useKey.setPressed(true);
            return;
        }

        if (!cfg.autoEat || Util.busy != null || mc.currentScreen != null) return;
        if (mc.player.getHungerManager().getFoodLevel() > cfg.eatBelowBars * 2) return;

        int slot = -1;
        for (int i = 0; i < 9; i++) if (isFood(mc.player.getInventory().getStack(i))) { slot = i; break; }
        if (slot == -1) {
            for (int i = 9; i < 36; i++) {
                if (isFood(mc.player.getInventory().getStack(i))) {
                    Util.swap(mc, i, mc.player.getInventory().getSelectedSlot());
                    return; // eat next tick
                }
            }
            return;
        }

        prevSlot = mc.player.getInventory().getSelectedSlot();
        Util.selectHotbar(mc, slot);
        startFood = mc.player.getHungerManager().getFoodLevel();
        eating = true;
        ticks = 0;
        Util.busy = "eat";
        mc.options.useKey.setPressed(true);
    }

    private static void stop(MinecraftClient mc) {
        mc.options.useKey.setPressed(false);
        eating = false;
        if (prevSlot != -1) Util.selectHotbar(mc, prevSlot);
        prevSlot = -1;
        if ("eat".equals(Util.busy)) Util.busy = null;
    }

    private static boolean isFood(ItemStack s) {
        return !s.isEmpty() && s.contains(DataComponentTypes.FOOD) && !BAD.contains(s.getItem());
    }
}
