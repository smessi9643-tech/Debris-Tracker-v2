package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;

/**
 * Mines ancient debris.
 * With Baritone installed: Baritone travels to and mines debris ("mine ancient_debris").
 * Without it (or with use-baritone off): mines any debris within reach.
 */
public final class DebrisMiner {
    private static boolean wasOn;
    private static boolean baritoneRunning;
    private static boolean baritonePaused;
    private static int retry;
    private static BlockPos target;

    private DebrisMiner() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;

        if (cfg.autoMiner != wasOn) {
            wasOn = cfg.autoMiner;
            if (wasOn) start(mc, cfg);
            else stop(mc);
        }
        if (!cfg.autoMiner) return;

        // Pause while eating / drinking
        if (Util.busy != null) {
            if (baritoneRunning && !baritonePaused) { BaritoneBridge.command("pause"); baritonePaused = true; }
            return;
        }
        if (baritonePaused) { BaritoneBridge.command("resume"); baritonePaused = false; }

        if (baritoneRunning) {
            if (!BaritoneBridge.isPathing() && ++retry >= 100) {
                retry = 0;
                BaritoneBridge.command("mine ancient_debris");
            }
            return;
        }

        mineNearby(mc, cfg);
    }

    private static void start(MinecraftClient mc, Config cfg) {
        target = null;
        retry = 0;
        if (cfg.useBaritone && BaritoneBridge.available()) {
            BaritoneBridge.command("set allowBreak true");
            if (cfg.lavaWalk) BaritoneBridge.command("set assumeWalkOnLava true");
            BaritoneBridge.command("mine ancient_debris");
            baritoneRunning = true;
            msg(mc, "Auto Miner started (Baritone).");
        } else {
            baritoneRunning = false;
            msg(mc, cfg.useBaritone
                ? "Baritone not installed - only mining debris within reach."
                : "Auto Miner started (nearby only).");
        }
    }

    private static void stop(MinecraftClient mc) {
        if (baritoneRunning) BaritoneBridge.command("stop");
        baritoneRunning = false;
        baritonePaused = false;
        target = null;
        if (mc.interactionManager != null) mc.interactionManager.cancelBlockBreaking();
    }

    private static void mineNearby(MinecraftClient mc, Config cfg) {
        double reachSq = cfg.mineReach * cfg.mineReach;
        Vec3d eye = mc.player.getEyePos();

        if (target != null && (!mc.world.getBlockState(target).isOf(Blocks.ANCIENT_DEBRIS)
            || eye.squaredDistanceTo(Vec3d.ofCenter(target)) > reachSq)) {
            target = null;
        }
        if (target == null) {
            target = DebrisFinder.DEBRIS.stream()
                .filter(p -> eye.squaredDistanceTo(Vec3d.ofCenter(p)) <= reachSq)
                .filter(p -> mc.world.getBlockState(p).isOf(Blocks.ANCIENT_DEBRIS))
                .min(Comparator.comparingDouble(p -> eye.squaredDistanceTo(Vec3d.ofCenter(p))))
                .orElse(null);
            if (target == null) return;
        }

        BlockState state = mc.world.getBlockState(target);
        selectBestTool(mc, state);

        // Look at it
        Vec3d d = Vec3d.ofCenter(target).subtract(eye);
        float yaw = (float) (MathHelper.atan2(d.z, d.x) * 180 / Math.PI) - 90f;
        float pitch = (float) -(MathHelper.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180 / Math.PI);
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);

        Direction side = Direction.UP;
        mc.interactionManager.updateBlockBreakingProgress(target, side);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private static void selectBestTool(MinecraftClient mc, BlockState state) {
        int best = -1;
        float bestSpeed = 1f;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            float speed = s.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) { bestSpeed = speed; best = i; }
        }
        if (best != -1) Util.selectHotbar(mc, best);
    }

    private static void msg(MinecraftClient mc, String s) {
        mc.player.sendMessage(Text.literal("[Debris Hunter] " + s), false);
    }
}
