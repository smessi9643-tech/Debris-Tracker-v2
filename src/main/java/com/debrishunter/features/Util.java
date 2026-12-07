package com.debrishunter.features;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;

public final class Util {
    /** Which feature is currently holding right-click (eating/drinking), so they don't fight. */
    public static String busy = null;

    private Util() {}

    /** Player inventory index (0-8 hotbar, 9-35 main) -> slot id in the player's inventory screen. */
    public static int toScreenSlot(int invIndex) {
        return invIndex < 9 ? 36 + invIndex : invIndex;
    }

    /** Swap an inventory slot with a hotbar slot (0-8), or with the offhand (40). */
    public static void swap(MinecraftClient mc, int invIndex, int hotbarOrOffhand) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, toScreenSlot(invIndex),
            hotbarOrOffhand, SlotActionType.SWAP, mc.player);
    }

    public static void selectHotbar(MinecraftClient mc, int slot) {
        mc.player.getInventory().setSelectedSlot(slot);
    }

    public static Set<Item> parseItems(String list) {
        Set<Item> out = new HashSet<>();
        for (String s : list.split(",")) {
            s = s.trim().toLowerCase();
            if (s.isEmpty()) continue;
            Identifier id = s.contains(":") ? Identifier.tryParse(s) : Identifier.ofVanilla(s);
            if (id != null && Registries.ITEM.containsId(id)) out.add(Registries.ITEM.get(id));
        }
        return out;
    }

    public static Set<Block> parseBlocks(String list) {
        Set<Block> out = new HashSet<>();
        for (String s : list.split(",")) {
            s = s.trim().toLowerCase();
            if (s.isEmpty()) continue;
            Identifier id = s.contains(":") ? Identifier.tryParse(s) : Identifier.ofVanilla(s);
            if (id != null && Registries.BLOCK.containsId(id)) out.add(Registries.BLOCK.get(id));
        }
        return out;
    }
}
