package com.debrishunter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Every setting in the mod. Saved to .minecraft/config/debrishunter.json */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("debrishunter.json");
    public static Config INSTANCE = new Config();

    // ---- Debris ESP (outline) ----
    public boolean debrisEsp = true;
    public int debrisColor = 0xFFFF7828;
    public double debrisLineWidth = 2.5;
    public int scanMinY = 8;
    public int scanMaxY = 119;
    public boolean debrisNotify = true;

    // ---- Tracers ----
    public boolean tracers = true;
    public boolean tracersToDebris = true;
    public boolean tracersToPlayers = true;
    public int debrisTracerColor = 0xFFFFC800;
    public int playerTracerColor = 0xFFFF3030;

    // ---- Player ESP ----
    public boolean playerEsp = true;
    public int playerEspColor = 0xFFFF3030;

    // ---- Auto Miner ----
    public boolean autoMiner = false;
    public boolean useBaritone = true;
    public double mineReach = 4.5;
    public boolean lavaWalk = true;

    // ---- Junk dropper ----
    public boolean junkDropper = true;
    public String junkItems = "minecraft:netherrack, minecraft:blackstone, minecraft:dirt, minecraft:quartz, minecraft:basalt, minecraft:gravel, minecraft:soul_sand, minecraft:soul_soil";
    public int junkDelay = 2;

    // ---- Auto eat ----
    public boolean autoEat = true;
    public int eatBelowBars = 4;

    // ---- Auto totem ----
    public boolean autoTotem = true;

    // ---- Auto fire res ----
    public boolean autoFireRes = true;
    public boolean fireResAlways = false;
    public int fireResRefreshSeconds = 10;

    // ---- Safety logout ----
    public boolean playerLogout = true;
    public int logoutRange = 30;
    public boolean totemLogout = true;

    // ---- Freecam ----
    public boolean freecam = false;
    public double freecamSpeed = 1.0;

    // ---- Xray ----
    public boolean xray = false;
    public String xrayBlocks = "minecraft:ancient_debris, minecraft:nether_quartz_ore, minecraft:nether_gold_ore, minecraft:diamond_ore, minecraft:deepslate_diamond_ore, minecraft:chest";
    public boolean xrayHideLiquids = true;

    // ---- Spoof (client-side) ----
    public boolean nameSpoof = false;
    public String fakeName = "Player";
    public boolean skinSpoof = false;

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader r = Files.newBufferedReader(FILE)) {
                    Config c = GSON.fromJson(r, Config.class);
                    if (c != null) INSTANCE = c;
                }
            }
        } catch (Exception e) {
            DebrisHunter.LOG.warn("Couldn't read config, using defaults", e);
        }
        // Toggles that shouldn't survive a restart
        INSTANCE.freecam = false;
        INSTANCE.xray = false;
        INSTANCE.autoMiner = false;
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(INSTANCE, w);
        } catch (Exception e) {
            DebrisHunter.LOG.warn("Couldn't save config", e);
        }
    }
}
