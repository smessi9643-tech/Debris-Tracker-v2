package com.debrishunter.features;

import com.debrishunter.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Detaches the camera so you can fly it around while your player stands still. */
public final class Freecam {
    public static boolean active;
    private static boolean wasOn;
    private static double x, y, z, prevX, prevY, prevZ;
    public static float yaw, pitch;

    private Freecam() {}

    public static void tick(MinecraftClient mc) {
        Config cfg = Config.INSTANCE;
        if (cfg.freecam != wasOn) {
            wasOn = cfg.freecam;
            if (wasOn) {
                Vec3d eye = mc.player.getEyePos();
                x = prevX = eye.x; y = prevY = eye.y; z = prevZ = eye.z;
                yaw = mc.player.getYaw();
                pitch = mc.player.getPitch();
                active = true;
            } else {
                active = false;
            }
        }
        if (!active) return;

        prevX = x; prevY = y; prevZ = z;

        double speed = cfg.freecamSpeed * (mc.options.sprintKey.isPressed() ? 2 : 1);
        double f = 0, s = 0, v = 0;
        if (mc.options.forwardKey.isPressed()) f++;
        if (mc.options.backKey.isPressed()) f--;
        if (mc.options.leftKey.isPressed()) s++;
        if (mc.options.rightKey.isPressed()) s--;
        if (mc.options.jumpKey.isPressed()) v++;
        if (mc.options.sneakKey.isPressed()) v--;

        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad), cos = Math.cos(rad);
        double dx = (s * cos - f * sin);
        double dz = (f * cos + s * sin);
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len > 0) { dx /= len; dz /= len; }

        x += dx * speed;
        z += dz * speed;
        y += v * speed;
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    public static double getX(float t) { return MathHelper.lerp(t, prevX, x); }
    public static double getY(float t) { return MathHelper.lerp(t, prevY, y); }
    public static double getZ(float t) { return MathHelper.lerp(t, prevZ, z); }
}
