package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Set;

/** Throws out junk like netherrack, blackstone, dirt and quartz. */
public final class JunkDropper {
    private static int timer;
    private static String lastList;
    private static Set<Item> junk = Set.of();

    private JunkDropper() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;
        if (!cfg.junkDropper || mc.currentScreen != null) return;
        if (timer-- > 0) return;

        if (!cfg.junkItems.equals(lastList)) {
            lastList = cfg.junkItems;
            junk = Util.parseItems(cfg.junkItems);
        }

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && junk.contains(stack.getItem())) {
                // button 1 + THROW = drop the whole stack
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, Util.toScreenSlot(i), 1, SlotActionType.THROW, mc.player);
                timer = cfg.junkDelay;
                return;
            }
        }
    }
}
