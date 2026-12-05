package com.violet;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class VioletScreen extends Screen {
    private record Row(String label, Supplier<String> value, Runnable click) {}

    private static final int W = 270, RH = 22, HEADER = 40;
    private static final double[] SPEEDS = {0.5, 1.0, 2.0, 4.0};
    private final List<Row> rows = new ArrayList<>();

    public VioletScreen() { super(Text.literal("Violet Client")); }

    private Row toggle(String label, Supplier<Boolean> get, Consumer<Boolean> set, boolean refreshFps) {
        return new Row(label, () -> get.get() ? "ON" : "OFF", () -> {
            set.accept(!get.get());
            VioletConfig.save();
            if (refreshFps) FpsBooster.refresh();
        });
    }

    @Override
    protected void init() {
        VioletConfig c = VioletConfig.get();
        rows.clear();
        rows.add(toggle("FPS Boost", () -> c.fpsBoost, v -> c.fpsBoost = v, true));
        rows.add(toggle("  Reduce particles", () -> c.lowParticles, v -> c.lowParticles = v, true));
        rows.add(toggle("  Fast graphics", () -> c.fastGraphics, v -> c.fastGraphics = v, true));
        rows.add(toggle("  Disable clouds", () -> c.noClouds, v -> c.noClouds = v, true));
        rows.add(toggle("  Disable entity shadows", () -> c.noShadows, v -> c.noShadows = v, true));
        rows.add(toggle("  Disable smooth lighting", () -> c.noSmoothLighting, v -> c.noSmoothLighting = v, true));
        rows.add(toggle("  Lower entity distance", () -> c.lowEntityDistance, v -> c.lowEntityDistance = v, true));
        rows.add(new Row("Freecam speed", () -> "x" + c.freecamSpeed, () -> {
            int i = 0;
            for (int k = 0; k < SPEEDS.length; k++) if (SPEEDS[k] == c.freecamSpeed) i = k;
            c.freecamSpeed = SPEEDS[(i + 1) % SPEEDS.length];
            VioletConfig.save();
        }));
        rows.add(toggle("HUD overlay", () -> c.hud, v -> c.hud = v, false));
        rows.add(toggle("FPS counter", () -> c.fpsCounter, v -> c.fpsCounter = v, false));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - (HEADER + rows.size() * RH + 16)) / 2; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xD00B0414, 0xD02A0E4F);

        int x = left(), t = top(), b = t + HEADER + rows.size() * RH + 16;
        ctx.fill(x - 2, t - 2, x + W + 2, b + 2, 0xFF7B2FF7);           // border
        ctx.fill(x, t, x + W, b, 0xF0160A29);                            // panel
        ctx.fillGradient(x, t, x + W, t + 30, 0xFF3B1478, 0xF0160A29);   // header glow
        ctx.drawCenteredTextWithShadow(textRenderer, "VIOLET CLIENT", width / 2, t + 11, 0xFFE9D5FF);
        ctx.fill(x + 10, t + 32, x + W - 10, t + 33, 0xFFA855F7);

        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int ry = t + HEADER + i * RH;
            boolean hover = mx >= x + 6 && mx <= x + W - 6 && my >= ry && my < ry + RH - 2;
            if (hover) ctx.fill(x + 6, ry, x + W - 6, ry + RH - 2, 0x55A855F7);
            ctx.drawTextWithShadow(textRenderer, r.label(), x + 12, ry + 7, hover ? 0xFFFFFFFF : 0xFFD8B4FE);
            String v = r.value().get();
            int col = v.equals("OFF") ? 0xFF6B5B8A : 0xFFC084FC;
            ctx.drawTextWithShadow(textRenderer, v, x + W - 12 - textRenderer.getWidth(v), ry + 7, col);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Right Shift to close", width / 2, b - 12, 0xFF7C6A9E);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), t = top();
        for (int i = 0; i < rows.size(); i++) {
            int ry = t + HEADER + i * RH;
            if (mx >= x + 6 && mx <= x + W - 6 && my >= ry && my < ry + RH - 2) {
                rows.get(i).click().run();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean shouldPause() { return false; }
}
