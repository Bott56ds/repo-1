package com.bottmc.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;

// animated picture backgrounds, drawn with rectangles inside the menu panel
public final class Scenery {
    public static final String[] NAMES = {"Rainforest", "Snowy", "Deep Sea", "Sunset", "Space", "Desert", "Blossom", "Nether", "Aurora", "City", "Holiday"};
    private static final int[][] SKY = {{0x1F4D3A, 0x08200F}, {0x1B2A4A, 0x6F8FB0}, {0x0A5C7A, 0x021326}, {0x40205A, 0xE8703A}, {0x05030F, 0x1B1040},
            {0x3A7BC8, 0xE8C07A}, {0x7A5A8A, 0xF0B0C8}, {0x3A0808, 0x8A2008}, {0x020818, 0x0A2030}, {0x0A0C24, 0x3A2850}, {0x0C1F3D, 0x3D6A99}};

    private static int mix(int a, int b, float f) {
        int r = (int) ((a >> 16 & 255) * (1 - f) + (b >> 16 & 255) * f), g = (int) ((a >> 8 & 255) * (1 - f) + (b >> 8 & 255) * f);
        return 0xFF000000 | r << 16 | g << 8 | (int) ((a & 255) * (1 - f) + (b & 255) * f);
    }
    private static void hill(GuiGraphicsExtractor g, int x, int bottom, int w, int base, int amp, double step, int color) {
        for (int i = 0; i < w; i += 3)
            g.fill(x + i, bottom - base - (int) (Math.abs(Math.sin(i / step)) * amp), x + Math.min(w, i + 3), bottom, color);
    }

    public static void lights(GuiGraphicsExtractor g, int x, int y, int w) {
        long t = System.currentTimeMillis();
        int[] bulbs = {0xFFFF4040, 0xFF40E060, 0xFFFFD040, 0xFF40A0FF};
        for (int i = 0; i * 16 + 10 < w; i++) {
            g.fill(x + i * 16, y, x + i * 16 + 16, y + 1, 0xFF1F5C32);
            g.fill(x + i * 16 + 6, y + 1, x + i * 16 + 10, y + 5, (t / 500 + i) % 3 != 0 ? bulbs[i % 4] : 0xFF555560);
        }
    }

    public static void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, int k) {
        long t = System.currentTimeMillis();
        for (int i = 0; i < h; i += 4) g.fill(x, y + i, x + w, y + Math.min(h, i + 4), mix(SKY[k][0], SKY[k][1], i / (float) h));
        int b = y + h;
        if (k == 0) {
            hill(g, x, b, w, 60, 30, 23, 0xFF12381F); hill(g, x, b, w, 25, 35, 14, 0xFF0B2614);
            for (int i = 0; i < 9; i++) g.fill(x + 20 + i * 47, y, x + 21 + i * 47, y + 30 + i * 29 % 60, 0xFF2F7A3A);
        }
        if (k == 1) { hill(g, x, b, w, 30, 40, 47, 0xFFB8CBE0); hill(g, x, b, w, 12, 20, 29, 0xFFEAF4FF); }
        if (k == 2) for (int i = 0; i < 14; i++) for (int s = 0; s < 40 + i * 13 % 50; s += 4)
            g.fill(x + 8 + i * 29 + (int) (Math.sin(t / 600.0 + s / 9.0 + i) * 3), b - s - 4, x + 11 + i * 29 + (int) (Math.sin(t / 600.0 + s / 9.0 + i) * 3), b - s, 0xFF1E8A5A);
        if (k == 3 || k == 5) {
            for (int r = 24; r > 0; r -= 2) g.fill(x + 300 - r, y + 130 - (int) Math.sqrt(576 - (r - 1) * (r - 1)), x + 300 + r, y + 132 - (int) Math.sqrt(576 - (r - 1) * (r - 1)), 0xFFFFD060);
            hill(g, x, b, w, 40, 30, 61, k == 3 ? 0xFF4A1E38 : 0xFFD0A050); hill(g, x, b, w, 18, 22, 37, k == 3 ? 0xFF25102A : 0xFFB88438);
        }
        if (k == 8) for (int i = 0; i < w; i += 6) {
            int top = y + 30 + (int) (Math.sin(i / 40.0 + t / 1500.0) * 18);
            g.fill(x + i, top, x + Math.min(w, i + 6), top + 45, 0x4030FFA0);
            g.fill(x + i, top + 45, x + Math.min(w, i + 6), top + 70, 0x2040A0FF);
        }
        if (k == 9) for (int i = 0; i < 17; i++) {
            int bx = x + i * 25, top = b - 40 - i * 37 % 80;
            g.fill(bx, top, Math.min(x + w, bx + 22), b, 0xFF12101F);
            for (int wy = top + 4; wy < b - 4; wy += 9) if ((wy + i * 7) % 4 != 0) g.fill(bx + 4, wy, bx + 8, wy + 3, 0xFFFFD870);
        }
        if (k == 10) {
            hill(g, x, b, w, 16, 16, 31, 0xFFEAF4FF);
            for (int n = 0; n < 6; n++) { // snowy pine trees along the bottom
                int tx = x + 30 + n * (w - 60) / 5;
                for (int r = 0; r < 24; r += 3) g.fill(tx - r / 2 - 2, b - 44 + r, tx + r / 2 + 2, b - 41 + r, r % 9 == 0 ? 0xFFEAF4FF : 0xFF14603A);
                g.fill(tx - 2, b - 20, tx + 2, b - 12, 0xFF5A3820);
            }
        }
        if (k == 7) hill(g, x, b, w, 14, 16, 19, 0xFFFF6A10);
        // moving bits: fireflies, snow, bubbles, stars, petals or embers
        int[] dot = {0xFFD8FF60, 0xFFFFFFFF, 0x90BFEFFF, 0, 0xFFFFFFFF, 0, 0xFFFF9EC4, 0xFFFFA030, 0xC0FFFFFF, 0, 0xFFFFFFFF};
        if (dot[k] != 0) for (int i = 0; i < 60; i++) {
            int move = (int) (t / (40 + i % 5 * 15)) + i * 41;
            int dy = k == 2 || k == 7 ? h - 4 - move % (h - 4) : k == 4 || k == 8 ? i * 71 % (h - 4) : move % (h - 4);
            int dx = Math.floorMod(i * 89 + (int) (Math.sin(t / 700.0 + i) * 9), w - 3);
            int s = k == 4 || k == 8 ? 1 : 2;
            g.fill(x + dx, y + dy, x + dx + s, y + dy + s, dot[k]);
        }
        g.fill(x, y, x + w, y + h, 0x50000000); // keeps text readable
    }
}
