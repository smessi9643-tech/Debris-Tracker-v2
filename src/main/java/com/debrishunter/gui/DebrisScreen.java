package com.debrishunter.gui;

import com.debrishunter.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** The Debris Hunter menu (Right Ctrl, or the config button in Mod Menu). */
public class DebrisScreen extends Screen {
    private static int selected = 0;

    private final Screen parent;
    private final List<Page> pages = new ArrayList<>();
    private final List<Label> labels = new ArrayList<>();
    private final List<Swatch> swatches = new ArrayList<>();

    public DebrisScreen(Screen parent) {
        super(Text.literal("Debris Hunter"));
        this.parent = parent;
        buildPages();
    }

    // ------------------------------------------------------------------ pages

    private void buildPages() {
        Config c = Config.INSTANCE;

        pages.add(new Page("Auto Miner", () -> c.autoMiner, v -> c.autoMiner = v)
            .bool("Use Baritone (travel to debris)", () -> c.useBaritone, v -> c.useBaritone = v)
            .num("Reach (nearby mode)", 1, 6, 0.5, () -> c.mineReach, v -> c.mineReach = v)
            .bool("Lava walking (Baritone)", () -> c.lavaWalk, v -> c.lavaWalk = v));

        pages.add(new Page("Debris ESP", () -> c.debrisEsp, v -> c.debrisEsp = v)
            .color("Outline color", () -> c.debrisColor, v -> c.debrisColor = v)
            .num("Line width", 1, 8, 0.5, () -> c.debrisLineWidth, v -> c.debrisLineWidth = v)
            .num("Scan min Y", -64, 320, 1, () -> c.scanMinY, v -> c.scanMinY = (int) v)
            .num("Scan max Y", -64, 320, 1, () -> c.scanMaxY, v -> c.scanMaxY = (int) v)
            .bool("Chat message when found", () -> c.debrisNotify, v -> c.debrisNotify = v));

        pages.add(new Page("Tracers", () -> c.tracers, v -> c.tracers = v)
            .bool("Tracers to debris", () -> c.tracersToDebris, v -> c.tracersToDebris = v)
            .bool("Tracers to players", () -> c.tracersToPlayers, v -> c.tracersToPlayers = v)
            .color("Debris tracer color", () -> c.debrisTracerColor, v -> c.debrisTracerColor = v)
            .color("Player tracer color", () -> c.playerTracerColor, v -> c.playerTracerColor = v));

        pages.add(new Page("Player ESP", () -> c.playerEsp, v -> c.playerEsp = v)
            .color("Glow color", () -> c.playerEspColor, v -> c.playerEspColor = v));

        pages.add(new Page("Xray", () -> c.xray, v -> c.xray = v)
            .bool("Hide lava & water", () -> c.xrayHideLiquids, v -> c.xrayHideLiquids = v)
            .text("Visible blocks", () -> c.xrayBlocks, v -> c.xrayBlocks = v));

        pages.add(new Page("Freecam", () -> c.freecam, v -> c.freecam = v)
            .num("Speed", 0.1, 5, 0.1, () -> c.freecamSpeed, v -> c.freecamSpeed = v)
            .info("Hold Sprint to go 2x faster."));

        pages.add(new Page("Junk Dropper", () -> c.junkDropper, v -> c.junkDropper = v)
            .text("Junk items", () -> c.junkItems, v -> c.junkItems = v)
            .num("Delay (ticks)", 0, 20, 1, () -> c.junkDelay, v -> c.junkDelay = (int) v));

        pages.add(new Page("Auto Eat", () -> c.autoEat, v -> c.autoEat = v)
            .num("Eat at or below (bars)", 1, 10, 1, () -> c.eatBelowBars, v -> c.eatBelowBars = (int) v));

        pages.add(new Page("Auto Totem", () -> c.autoTotem, v -> c.autoTotem = v)
            .info("Keeps a totem in your offhand."));

        pages.add(new Page("Auto Fire Res", () -> c.autoFireRes, v -> c.autoFireRes = v)
            .bool("Keep active all the time", () -> c.fireResAlways, v -> c.fireResAlways = v)
            .num("Re-pot at (seconds left)", 0, 60, 1, () -> c.fireResRefreshSeconds, v -> c.fireResRefreshSeconds = (int) v)
            .info("Does nothing if you have no fire res potions."));

        pages.add(new Page("Safety Logout", () -> c.playerLogout, v -> c.playerLogout = v)
            .num("Player range (blocks)", 1, 60, 1, () -> c.logoutRange, v -> c.logoutRange = (int) v)
            .bool("Log out when out of totems", () -> c.totemLogout, v -> c.totemLogout = v));

        pages.add(new Page("Spoof", () -> c.nameSpoof, v -> c.nameSpoof = v)
            .text("Fake name", () -> c.fakeName, v -> c.fakeName = v)
            .bool("Skin spoof (default skin)", () -> c.skinSpoof, v -> c.skinSpoof = v)
            .info("Only changes what YOU see."));
    }

    // ----------------------------------------------------------------- layout

    @Override
    protected void init() {
        clearChildren();
        labels.clear();
        swatches.clear();
        if (selected >= pages.size()) selected = 0;

        int listX = 8, listW = 120, rowH = 18, gap = 2;
        int y = 24;
        for (int i = 0; i < pages.size(); i++) {
            Page p = pages.get(i);
            int idx = i;
            String mark = p.enabled.get() ? "§a● " : "§7○ ";
            String name = (i == selected ? "§e" : "§f") + p.name;
            addDrawableChild(ButtonWidget.builder(Text.literal(mark + name), b -> { selected = idx; init(); })
                .dimensions(listX, y, listW, rowH).build());
            y += rowH + gap;
        }

        int px = listX + listW + 10;
        int pw = Math.min(260, width - px - 8);
        Page page = pages.get(selected);
        y = 24;

        addDrawableChild(ButtonWidget.builder(onOff("Enabled", page.enabled.get()), b -> {
            page.setEnabled.accept(!page.enabled.get());
            init();
        }).dimensions(px, y, pw, 20).build());
        y += 26;

        for (Opt o : page.opts) y = o.add(this, px, y, pw);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
            .dimensions(width - 68, height - 26, 60, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(4, 20, 132, height - 4, 0x90000000);
        ctx.fill(136, 20, width - 4, height - 30, 0x90000000);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "§6§lDebris Hunter", 8, 8, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§7" + pages.get(selected).name, 140, 8, 0xFFFFFFFF);
        for (Label l : labels) ctx.drawTextWithShadow(textRenderer, l.text, l.x, l.y, 0xFFDDDDDD);
        for (Swatch s : swatches) {
            int col = s.color.getAsInt() | 0xFF000000;
            ctx.fill(s.x - 1, s.y - 1, s.x + 17, s.y + 17, 0xFFFFFFFF);
            ctx.fill(s.x, s.y, s.x + 16, s.y + 16, col);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        Config.save();
        if (client != null) client.setScreen(parent);
    }

    private static Text onOff(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "§aON" : "§cOFF"));
    }

    // ------------------------------------------------------------ option types

    private record Label(String text, int x, int y) {}
    private record Swatch(IntSupplier color, int x, int y) {}

    private interface Opt {
        /** Adds widgets at y and returns the next free y. */
        int add(DebrisScreen s, int x, int y, int w);
    }

    private static final class Page {
        final String name;
        final Supplier<Boolean> enabled;
        final Consumer<Boolean> setEnabled;
        final List<Opt> opts = new ArrayList<>();

        Page(String name, Supplier<Boolean> enabled, Consumer<Boolean> setEnabled) {
            this.name = name;
            this.enabled = enabled;
            this.setEnabled = setEnabled;
        }

        Page bool(String label, Supplier<Boolean> get, Consumer<Boolean> set) {
            opts.add((s, x, y, w) -> {
                s.addDrawableChild(ButtonWidget.builder(onOff(label, get.get()), b -> {
                    set.accept(!get.get());
                    b.setMessage(onOff(label, get.get()));
                }).dimensions(x, y, w, 20).build());
                return y + 22;
            });
            return this;
        }

        Page num(String label, double min, double max, double step, DoubleSupplier get, DoubleConsumer set) {
            opts.add((s, x, y, w) -> {
                s.addDrawableChild(new NumSlider(x, y, w, label, min, max, step, get, set));
                return y + 22;
            });
            return this;
        }

        Page text(String label, Supplier<String> get, Consumer<String> set) {
            opts.add((s, x, y, w) -> {
                s.labels.add(new Label(label + ":", x, y + 2));
                TextFieldWidget f = new TextFieldWidget(s.textRenderer, x, y + 12, w, 18, Text.literal(label));
                f.setMaxLength(2048);
                f.setText(get.get());
                f.setChangedListener(set);
                s.addDrawableChild(f);
                return y + 34;
            });
            return this;
        }

        Page color(String label, IntSupplier get, IntConsumer set) {
            opts.add((s, x, y, w) -> {
                s.labels.add(new Label(label + ":", x, y + 2));
                s.swatches.add(new Swatch(get, x + w - 16, y + 12));
                int sw = w - 22;
                int[] shifts = {16, 8, 0};
                String[] names = {"Red", "Green", "Blue"};
                int yy = y + 12;
                for (int i = 0; i < 3; i++) {
                    int shift = shifts[i];
                    s.addDrawableChild(new NumSlider(x, yy, sw, names[i], 0, 255, 1,
                        () -> (get.getAsInt() >> shift) & 0xFF,
                        v -> set.accept((get.getAsInt() & ~(0xFF << shift)) | (((int) v & 0xFF) << shift) | 0xFF000000)));
                    yy += 18;
                }
                return yy + 4;
            });
            return this;
        }

        Page info(String text) {
            opts.add((s, x, y, w) -> {
                s.labels.add(new Label("§7" + text, x, y + 4));
                return y + 16;
            });
            return this;
        }
    }

    private static final class NumSlider extends SliderWidget {
        private final String label;
        private final double min, max, step;
        private final DoubleConsumer set;

        NumSlider(int x, int y, int w, String label, double min, double max, double step, DoubleSupplier get, DoubleConsumer set) {
            super(x, y, w, 16, Text.empty(), (Math.max(min, Math.min(max, get.getAsDouble())) - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.step = step;
            this.set = set;
            updateMessage();
        }

        private double current() {
            double v = min + value * (max - min);
            v = Math.round(v / step) * step;
            return Math.max(min, Math.min(max, v));
        }

        @Override
        protected void updateMessage() {
            double v = current();
            String shown = step >= 1 ? Integer.toString((int) Math.round(v)) : String.format("%.1f", v);
            setMessage(Text.literal(label + ": " + shown));
        }

        @Override
        protected void applyValue() {
            set.accept(current());
        }
    }
}
