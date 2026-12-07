package com.debrishunter.features;

import com.debrishunter.Config;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Keeps a list of every ancient debris block in loaded chunks. */
public final class DebrisFinder {
    public static final Set<BlockPos> DEBRIS = ConcurrentHashMap.newKeySet();
    private static final Map<Long, WorldChunk> CHUNKS = new ConcurrentHashMap<>();
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "DebrisHunter-Scanner");
        t.setDaemon(true);
        return t;
    });
    private static int timer;

    private DebrisFinder() {}

    public static void init() {
        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            CHUNKS.put(chunk.getPos().toLong(), chunk);
            EXEC.execute(() -> scan(chunk, true));
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> {
            CHUNKS.remove(chunk.getPos().toLong());
            int cx = chunk.getPos().x, cz = chunk.getPos().z;
            DEBRIS.removeIf(p -> (p.getX() >> 4) == cx && (p.getZ() >> 4) == cz);
        });
    }

    public static void tick(MinecraftClient mc) {
        if (++timer % 20 == 0) {
            // Drop blocks that got mined
            DEBRIS.removeIf(p -> mc.world.isChunkLoaded(p) && !mc.world.getBlockState(p).isOf(Blocks.ANCIENT_DEBRIS));
        }
        if (timer % 100 == 0) {
            // Rescan nearby chunks to catch newly revealed / changed blocks
            int pcx = mc.player.getBlockPos().getX() >> 4, pcz = mc.player.getBlockPos().getZ() >> 4;
            for (WorldChunk c : CHUNKS.values()) {
                if (Math.abs(c.getPos().x - pcx) <= 3 && Math.abs(c.getPos().z - pcz) <= 3) {
                    EXEC.execute(() -> scan(c, false));
                }
            }
        }
    }

    public static void clear() {
        DEBRIS.clear();
        CHUNKS.clear();
    }

    private static void scan(WorldChunk chunk, boolean notify) {
        try {
            Config cfg = Config.INSTANCE;
            int sx = chunk.getPos().getStartX(), sz = chunk.getPos().getStartZ();
            int bottom = Math.max(cfg.scanMinY, chunk.getBottomY());
            int top = Math.min(cfg.scanMaxY, chunk.getBottomY() + chunk.getHeight() - 1);
            BlockPos.Mutable m = new BlockPos.Mutable();
            int found = 0;
            for (int x = 0; x < 16; x++)
                for (int z = 0; z < 16; z++)
                    for (int y = bottom; y <= top; y++) {
                        m.set(sx + x, y, sz + z);
                        if (chunk.getBlockState(m).isOf(Blocks.ANCIENT_DEBRIS) && DEBRIS.add(m.toImmutable())) found++;
                    }
            if (found > 0 && notify && cfg.debrisNotify) {
                int f = found;
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.execute(() -> {
                    if (mc.player != null) mc.player.sendMessage(Text.literal("[Debris Hunter] ").formatted(Formatting.GOLD)
                        .append(Text.literal("Found " + f + " ancient debris near " + sx + ", " + sz).formatted(Formatting.WHITE)), false);
                });
            }
        } catch (Throwable ignored) {
            // chunk got unloaded mid-scan
        }
    }
}
