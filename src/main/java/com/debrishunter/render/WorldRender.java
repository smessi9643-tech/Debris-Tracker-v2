package com.debrishunter.render;

import com.debrishunter.Config;
import com.debrishunter.features.DebrisFinder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Draws debris outlines and tracers through walls. */
public final class WorldRender {
    private static final RenderPipeline LINES_THROUGH_WALLS = RenderPipeline.builder(RenderPipelines.RENDERTYPE_LINES_SNIPPET)
        .withLocation(Identifier.of("debrishunter", "pipeline/lines_through_walls"))
        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
        .withDepthWrite(false)
        .build();

    private static final RenderLayer LINES = RenderLayer.of("debrishunter_lines",
        RenderSetup.builder(LINES_THROUGH_WALLS).build());

    private static VertexConsumerProvider.Immediate immediate;

    private WorldRender() {}

    public static void init() {
        WorldRenderEvents.END_MAIN.register(WorldRender::render);
    }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        Config cfg = Config.INSTANCE;
        boolean drawDebris = cfg.debrisEsp && !DebrisFinder.DEBRIS.isEmpty();
        boolean drawTracers = cfg.tracers && (cfg.tracersToDebris || cfg.tracersToPlayers);
        if (!drawDebris && !drawTracers) return;

        if (immediate == null) immediate = VertexConsumerProvider.immediate(new BufferAllocator(1 << 18));

        Vec3d cam = ctx.worldState().cameraRenderState.pos;
        MatrixStack matrices = ctx.matrices();
        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        MatrixStack.Entry entry = matrices.peek();
        VertexConsumer buf = immediate.getBuffer(LINES);
        float w = (float) cfg.debrisLineWidth;

        if (drawDebris) {
            for (BlockPos p : DebrisFinder.DEBRIS) {
                box(buf, entry, p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, cfg.debrisColor, w);
            }
        }

        if (drawTracers) {
            float pitch = mc.gameRenderer.getCamera().getPitch();
            float yaw = mc.gameRenderer.getCamera().getYaw();
            Vec3d start = cam.add(Vec3d.fromPolar(pitch, yaw));
            if (cfg.tracersToDebris) {
                for (BlockPos p : DebrisFinder.DEBRIS) {
                    line(buf, entry, start.x, start.y, start.z, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, cfg.debrisTracerColor, w);
                }
            }
            if (cfg.tracersToPlayers) {
                float td = ctx.gameRenderer().getCamera().getLastTickProgress();
                for (PlayerEntity pl : mc.world.getPlayers()) {
                    if (pl == mc.player) continue;
                    Vec3d pos = pl.getLerpedPos(td);
                    line(buf, entry, start.x, start.y, start.z, pos.x, pos.y + pl.getHeight() / 2, pos.z, cfg.playerTracerColor, w);
                }
            }
        }

        matrices.pop();
        immediate.draw(LINES);
    }

    private static void line(VertexConsumer buf, MatrixStack.Entry e, double x1, double y1, double z1,
                             double x2, double y2, double z2, int color, float width) {
        float nx = (float) (x2 - x1), ny = (float) (y2 - y1), nz = (float) (z2 - z1);
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-6f) return;
        nx /= len; ny /= len; nz /= len;
        buf.vertex(e, (float) x1, (float) y1, (float) z1).color(color).normal(e, nx, ny, nz).lineWidth(width);
        buf.vertex(e, (float) x2, (float) y2, (float) z2).color(color).normal(e, nx, ny, nz).lineWidth(width);
    }

    private static void box(VertexConsumer b, MatrixStack.Entry e, double x1, double y1, double z1,
                            double x2, double y2, double z2, int c, float w) {
        // bottom
        line(b, e, x1, y1, z1, x2, y1, z1, c, w); line(b, e, x2, y1, z1, x2, y1, z2, c, w);
        line(b, e, x2, y1, z2, x1, y1, z2, c, w); line(b, e, x1, y1, z2, x1, y1, z1, c, w);
        // top
        line(b, e, x1, y2, z1, x2, y2, z1, c, w); line(b, e, x2, y2, z1, x2, y2, z2, c, w);
        line(b, e, x2, y2, z2, x1, y2, z2, c, w); line(b, e, x1, y2, z2, x1, y2, z1, c, w);
        // sides
        line(b, e, x1, y1, z1, x1, y2, z1, c, w); line(b, e, x2, y1, z1, x2, y2, z1, c, w);
        line(b, e, x2, y1, z2, x2, y2, z2, c, w); line(b, e, x1, y1, z2, x1, y2, z2, c, w);
    }
}
