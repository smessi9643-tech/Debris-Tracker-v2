package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

import java.util.Set;

/** Hides every block except the ones in the list (ancient debris by default). */
public final class Xray {
    public static volatile boolean active;
    private static boolean wasOn;
    private static String lastList;
    private static volatile Set<Block> visible = Set.of();
    private static final int NV_DURATION = 999999;

    private Xray() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;

        if (!cfg.xrayBlocks.equals(lastList)) {
            lastList = cfg.xrayBlocks;
            visible = Util.parseBlocks(cfg.xrayBlocks);
            if (active) mc.worldRenderer.reload();
        }

        if (cfg.xray != wasOn) {
            wasOn = cfg.xray;
            active = wasOn;
            mc.worldRenderer.reload();
            if (!active) {
                StatusEffectInstance nv = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
                if (nv != null && nv.getDuration() > NV_DURATION - 100000) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }

        // Keep things bright so ores aren't pitch black
        if (active && !mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, NV_DURATION, 0, false, false));
        }
    }

    public static boolean isVisible(BlockState state) {
        return visible.contains(state.getBlock());
    }

    public static boolean hideLiquids() {
        return active && Config.INSTANCE.xrayHideLiquids;
    }
}
