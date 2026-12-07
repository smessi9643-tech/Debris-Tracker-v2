package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;

/** Keeps a totem in your offhand. */
public final class AutoTotem {
    private static int cooldown;

    private AutoTotem() {}

    public static void tick(MinecraftClient mc) {
        if (!Config.INSTANCE.autoTotem) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen)) return;
        if (cooldown-- > 0) return;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (!mc.player.playerScreenHandler.getCursorStack().isEmpty()) return;

        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                Util.swap(mc, i, 40); // 40 = offhand
                cooldown = 2;
                return;
            }
        }
    }

    public static int count(MinecraftClient mc) {
        int n = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? mc.player.getOffHandStack().getCount() : 0;
        for (int i = 0; i < 36; i++) {
            var s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.TOTEM_OF_UNDYING)) n += s.getCount();
        }
        return n;
    }
}
