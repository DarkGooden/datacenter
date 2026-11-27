package com.gitgaming.datacenter.client.screen;

import net.minecraft.client.gui.GuiGraphics;

/** Flat "server room" GUI style drawn with fills, so no GUI textures are needed. */
public final class GuiDraw {
    public static final int TEXT = 0xFFE3E8EE;
    public static final int TEXT_DIM = 0xFF8D9AA8;
    public static final int ACCENT = 0xFF2FD4FF;
    public static final int GREEN = 0xFF3FD46A;
    public static final int YELLOW = 0xFFE0C23F;
    public static final int ORANGE = 0xFFFF8A2F;
    public static final int RED = 0xFFFF4545;

    private GuiDraw() {}

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF07090C);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF1C2128);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, ACCENT);
    }

    /** Slot background for an item drawn at (x, y). */
    public static void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF3A4552);
        g.fill(x, y, x + 17, y + 17, 0xFF2A323C);
        g.fill(x, y, x + 16, y + 16, 0xFF101419);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float fraction, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF3A4552);
        g.fill(x, y, x + w, y + h, 0xFF101419);
        int filled = Math.round(w * Math.max(0.0f, Math.min(1.0f, fraction)));
        if (filled > 0) g.fill(x, y, x + filled, y + h, color);
    }

    /** Flat button background. */
    public static void button(GuiGraphics g, int x, int y, int w, int h, boolean hovered) {
        g.fill(x, y, x + w, y + h, hovered ? 0xFF4A5868 : 0xFF3A4552);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, hovered ? 0xFF33404D : 0xFF242C35);
    }

    public static int temperatureColor(double t) {
        if (t < 50) return GREEN;
        if (t < 70) return YELLOW;
        if (t < 100) return ORANGE;
        return RED;
    }
}
