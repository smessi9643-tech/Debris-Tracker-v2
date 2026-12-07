package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Logs out when a player comes close (shows their name) or when you run out of totems. */
public final class SafetyLogout {
    private static boolean hadTotems;

    private SafetyLogout() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;

        if (cfg.playerLogout) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                double dist = mc.player.distanceTo(p);
                if (dist <= cfg.logoutRange) {
                    disconnect(mc, Text.literal("Player ")
                        .append(Text.literal(p.getName().getString()).formatted(Formatting.RED, Formatting.BOLD))
                        .append(Text.literal(" was " + Math.round(dist) + " blocks away.")));
                    return;
                }
            }
        }

        if (cfg.totemLogout) {
            int totems = AutoTotem.count(mc);
            if (totems > 0) hadTotems = true;
            else if (hadTotems) {
                hadTotems = false;
                disconnect(mc, Text.literal("You ran out of totems."));
            }
        }
    }

    public static void reset() {
        hadTotems = false;
    }

    private static void disconnect(MinecraftClient mc, Text reason) {
        Config.INSTANCE.autoMiner = false;
        MutableText text = Text.literal("[Debris Hunter] ").formatted(Formatting.GOLD);
        text.append(reason.copy().formatted(Formatting.WHITE));
        mc.player.networkHandler.onDisconnect(new DisconnectS2CPacket(text));
    }
}
