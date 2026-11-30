package dev.kengu.client;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Animovana modra vrstva pres vsechny obrazovky (menu, inventar, nastaveni...). */
public final class KenguGui {
    // Paleta
    public static final int NAVY = 0x040A1C;
    public static final int DEEP = 0x0B2F7A;
    public static final int BLUE = 0x1E5FD8;
    public static final int BRIGHT = 0x4FA3FF;
    public static final int CYAN = 0x8FD3FF;
    public static final int WHITE = 0xE6F2FF;

    private static final long START = System.nanoTime();
    private static final int PARTICLES = 36;
    private static final float[] PX = new float[PARTICLES];
    private static final float[] PY = new float[PARTICLES];
    private static final float[] SPEED = new float[PARTICLES];
    private static final float[] PHASE = new float[PARTICLES];
    private static final int[] SIZE = new int[PARTICLES];

    static {
        Random r = new Random(1337L);
        for (int i = 0; i < PARTICLES; i++) {
            PX[i] = r.nextFloat();
            PY[i] = r.nextFloat();
            SPEED[i] = 0.015f + r.nextFloat() * 0.04f;
            PHASE[i] = r.nextFloat() * 6.2831f;
            SIZE[i] = 1 + r.nextInt(2);
        }
    }

    private KenguGui() {}

    public static void render(Screen screen, GuiGraphics g) {
        int w = screen.width;
        int h = screen.height;
        float t = (System.nanoTime() - START) / 1_000_000_000f;

        // 1) jemna modra vinetace shora a zdola
        g.fillGradient(0, 0, w, h / 3, argb(70, BLUE), argb(0, BLUE));
        g.fillGradient(0, h - h / 3, w, h, argb(0, DEEP), argb(100, DEEP));

        // 2) svetelny pas, ktery pomalu putuje shora dolu
        float p = (t * 0.10f) % 1.0f;
        int bandY = (int) (p * (h + 120)) - 60;
        g.fillGradient(0, bandY, w, bandY + 30, argb(0, BRIGHT), argb(26, BRIGHT));
        g.fillGradient(0, bandY + 30, w, bandY + 60, argb(26, BRIGHT), argb(0, BRIGHT));

        // 3) plovouci casticky
        for (int i = 0; i < PARTICLES; i++) {
            float x = PX[i] * w + (float) Math.sin(t * 0.6f + PHASE[i]) * 14f;
            float y = (((PY[i] - t * SPEED[i]) % 1f) + 1f) % 1f * h;
            int a = 40 + (int) (30 * Math.sin(t * 1.5f + PHASE[i] * 2f));
            g.fill((int) x, (int) y, (int) x + SIZE[i], (int) y + SIZE[i], argb(a, CYAN));
        }

        // 4) animovany pruh nahore
        int segs = 48;
        for (int s = 0; s < segs; s++) {
            float u = s / (float) segs;
            float k = 0.5f + 0.5f * (float) Math.sin(t * 2f - u * 6f);
            int x0 = (int) (u * w);
            int x1 = (int) ((s + 1) / (float) segs * w);
            g.fill(x0, 0, x1, 2, argb(140 + (int) (100 * k), lerpRgb(BLUE, CYAN, k)));
        }

        // 5) maly znacka v rohu
        Font font = Minecraft.getInstance().font;
        String mark = "KENGU CLIENT";
        int a = 150 + (int) (60 * Math.sin(t * 2f));
        g.drawString(font, mark, w - font.width(mark) - 5, 5, argb(a, CYAN), false);
    }

    // ---- pomocne funkce ----

    public static int argb(int alpha, int rgb) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int lerpRgb(int c1, int c2, float t) {
        float k = clamp01(t);
        int r = (int) (((c1 >> 16) & 255) * (1 - k) + ((c2 >> 16) & 255) * k);
        int gr = (int) (((c1 >> 8) & 255) * (1 - k) + ((c2 >> 8) & 255) * k);
        int b = (int) ((c1 & 255) * (1 - k) + (c2 & 255) * k);
        return (r << 16) | (gr << 8) | b;
    }

    public static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    public static float easeOutCubic(float t) {
        float k = 1f - clamp01(t);
        return 1f - k * k * k;
    }

    public static float easeInOut(float t) {
        float k = clamp01(t);
        return k * k * (3f - 2f * k);
    }
}
