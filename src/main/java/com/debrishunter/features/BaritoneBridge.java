package com.debrishunter.features;

import com.debrishunter.DebrisHunter;

import java.lang.reflect.Method;

/** Talks to Baritone (if installed) without needing it to compile. */
public final class BaritoneBridge {
    private static Boolean available;
    private static Method getProvider, getPrimary, getCommandManager, execute, getPathing, isPathing;

    private BaritoneBridge() {}

    public static boolean available() {
        if (available == null) {
            try {
                Class<?> api = Class.forName("baritone.api.BaritoneAPI");
                Class<?> provider = Class.forName("baritone.api.IBaritoneProvider");
                Class<?> baritone = Class.forName("baritone.api.IBaritone");
                Class<?> cmd = Class.forName("baritone.api.command.manager.ICommandManager");
                Class<?> pathing = Class.forName("baritone.api.behavior.IPathingBehavior");
                getProvider = api.getMethod("getProvider");
                getPrimary = provider.getMethod("getPrimaryBaritone");
                getCommandManager = baritone.getMethod("getCommandManager");
                execute = cmd.getMethod("execute", String.class);
                getPathing = baritone.getMethod("getPathingBehavior");
                isPathing = pathing.getMethod("isPathing");
                available = true;
            } catch (Throwable t) {
                available = false;
            }
        }
        return available;
    }

    private static Object primary() throws Exception {
        return getPrimary.invoke(getProvider.invoke(null));
    }

    public static void command(String command) {
        if (!available()) return;
        try {
            Object cm = getCommandManager.invoke(primary());
            execute.invoke(cm, command);
        } catch (Throwable t) {
            DebrisHunter.LOG.warn("Baritone command failed: {}", command, t);
        }
    }

    public static boolean isPathing() {
        if (!available()) return false;
        try {
            return (boolean) isPathing.invoke(getPathing.invoke(primary()));
        } catch (Throwable t) {
            return false;
        }
    }
}
