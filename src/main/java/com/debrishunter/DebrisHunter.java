package com.debrishunter;

import com.debrishunter.features.*;
import com.debrishunter.gui.DebrisScreen;
import com.debrishunter.render.WorldRender;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DebrisHunter implements ClientModInitializer {
    public static final String MOD_ID = "debrishunter";
    public static final Logger LOG = LoggerFactory.getLogger("Debris Hunter");

    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.debrishunter.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, category));

        DebrisFinder.init();
        WorldRender.init();

        ClientTickEvents.END_CLIENT_TICK.register(DebrisHunter::onTick);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> SafetyLogout.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            DebrisFinder.clear();
            Config.INSTANCE.freecam = false;
            Config.INSTANCE.autoMiner = false;
            Freecam.active = false;
        });
    }

    private static void onTick(MinecraftClient mc) {
        while (menuKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new DebrisScreen(null));
        }

        if (mc.player == null || mc.world == null) return;

        Freecam.tick(mc);
        Xray.tick(mc);
        SafetyLogout.tick(mc);
        if (mc.player == null) return; // we may have just logged out

        AutoTotem.tick(mc);
        AutoEat.tick(mc);
        AutoFireRes.tick(mc);
        JunkDropper.tick(mc);
        DebrisMiner.tick(mc);
        DebrisFinder.tick(mc);
    }
}
