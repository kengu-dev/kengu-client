package dev.kengu.client;

import static dev.kengu.client.KenguGui.argb;
import static dev.kengu.client.KenguGui.clamp01;
import static dev.kengu.client.KenguGui.easeInOut;
import static dev.kengu.client.KenguGui.easeOutCubic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Uvodni loading animace "Kengu Client" - trva 1.5 s pri prvnim zobrazeni hlavniho menu. */
public final class KenguIntro {
    private static final float DURATION = 1.5f;
    private static long start = -1L;
    private static boolean done = false;

    private KenguIntro() {}

    public static void startOnce() {
        if (start < 0L && !done) {
            start = System.nanoTime();
        }
    }

    public static void render(Screen screen, GuiGraphics g) {
        if (start < 0L) {
            return;
        }
        float t = (System.nanoTime() - start) / 1_000_000_000f;
        if (t >= DURATION) {
            start = -1L;
            done = true;
            return;
        }

        int w = screen.width;
        int h = screen.height;
        int cx = w / 2;
        int cy = h / 2;
        Font font = Minecraft.getInstance().font;

        // posledních 0.35 s se vse plynule rozplyne do hlavniho menu
        float alpha = 1f - easeInOut((t - 1.15f) / 0.35f);

        // pozadi
        int bgA = (int) (255 * alpha);
        g.fillGradient(0, 0, w, h, argb(bgA, KenguGui.NAVY), argb(bgA, KenguGui.DEEP));
        if (alpha < 0.03f) {
            return;
        }

        float appear = easeOutCubic(t / 0.55f);
        int a = (int) (255 * alpha * appear);

        // zare za logem
        int glow = (int) (50 * alpha * appear);
        g.fillGradient(0, cy - 70, w, cy - 10, argb(0, KenguGui.BLUE), argb(glow, KenguGui.BLUE));
        g.fillGradient(0, cy - 10, w, cy + 50, argb(glow, KenguGui.BLUE), argb(0, KenguGui.BLUE));

        // logo "KENGU" - modry okraj + bily text, mirne se zvetsuje do finalni velikosti
        String title = "KENGU";
        float scale = 5f - 0.8f * (1f - appear);
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(cx, cy - 26);
        pose.scale(scale, scale);
        int tx = -font.width(title) / 2;
        int ty = -font.lineHeight / 2;
        if (a >= 8) {
            int ga = a / 3;
            g.drawString(font, title, tx - 1, ty, argb(ga, KenguGui.BRIGHT), false);
            g.drawString(font, title, tx + 1, ty, argb(ga, KenguGui.BRIGHT), false);
            g.drawString(font, title, tx, ty - 1, argb(ga, KenguGui.BRIGHT), false);
            g.drawString(font, title, tx, ty + 1, argb(ga, KenguGui.BRIGHT), false);
            g.drawString(font, title, tx, ty, argb(a, KenguGui.WHITE), false);
        }
        pose.popMatrix();

        // linka pod logem, ktera se roztahuje
        int lineW = (int) (130 * easeOutCubic((t - 0.15f) / 0.6f));
        g.fill(cx - lineW / 2, cy + 2, cx + lineW / 2, cy + 4, argb((int) (255 * alpha), KenguGui.BRIGHT));

        // podnadpis "C L I E N T"
        float subAppear = easeOutCubic((t - 0.2f) / 0.5f);
        int subA = (int) (255 * alpha * subAppear);
        if (subA >= 8) {
            String sub = "C L I E N T";
            pose.pushMatrix();
            pose.translate(cx, cy + 16);
            pose.scale(1.6f, 1.6f);
            g.drawString(font, sub, -font.width(sub) / 2, -font.lineHeight / 2, argb(subA, KenguGui.CYAN), false);
            pose.popMatrix();
        }

        // progress bar
        float prog = easeInOut(clamp01(t / 1.2f));
        int bw = 150;
        int bx = cx - bw / 2;
        int by = cy + 40;
        int barA = (int) (255 * alpha);
        g.fill(bx - 1, by - 1, bx + bw + 1, by + 4, argb((int) (120 * alpha), KenguGui.BLUE));
        g.fill(bx, by, bx + bw, by + 3, argb(barA, 0x0C1E4A));
        int fillW = (int) (bw * prog);
        if (fillW > 0) {
            g.fill(bx, by, bx + fillW, by + 3, argb(barA, KenguGui.BRIGHT));
            g.fill(Math.max(bx, bx + fillW - 4), by, bx + fillW, by + 3, argb(barA, KenguGui.WHITE));
        }

        // procenta
        int pa = (int) (200 * alpha);
        if (pa >= 8) {
            String label = "Loading  " + (int) (prog * 100) + "%";
            g.drawString(font, label, cx - font.width(label) / 2, by + 9, argb(pa, 0xA9C8FF), false);
        }
    }
}
