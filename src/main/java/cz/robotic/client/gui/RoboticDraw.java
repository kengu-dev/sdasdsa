package cz.robotic.client.gui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Drawing helpers: rounded rectangles, outlines, toggle switches and textures.
 * Everything honours a global alpha so whole screens can fade in and out.
 */
public final class RoboticDraw {
    private static float alpha = 1.0f;

    private RoboticDraw() {}

    // ------------------------------------------------------------------ global alpha

    public static void setAlpha(float value) {
        alpha = Math.max(0.0f, Math.min(1.0f, value));
    }

    public static float getAlpha() {
        return alpha;
    }

    /** Multiplies the alpha channel of an ARGB colour with the global alpha. */
    public static int fade(int argb) {
        if (alpha >= 0.999f) return argb;
        int a = (int) (((argb >>> 24) & 0xFF) * alpha);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static int withAlpha(int rgb, int alpha255) {
        return (alpha255 << 24) | (rgb & 0xFFFFFF);
    }

    /** Linear blend between two ARGB colours (t = 0 -> a, t = 1 -> b). */
    public static int mix(int a, int b, float t) {
        int aa = (int) (((a >>> 24) & 0xFF) * (1 - t) + ((b >>> 24) & 0xFF) * t);
        int ar = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int ag = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int ab = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    // ------------------------------------------------------------------ shapes

    public static void fill(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1, y1, x2, y2, fade(color));
    }

    public static void roundedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int c = fade(color);
        if ((c >>> 24) == 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int dy = -1;
            if (row < r) dy = r - row - 1;
            else if (h - row - 1 < r) dy = r - (h - row - 1) - 1;
            int inset = 0;
            if (dy >= 0) {
                double d = dy + 0.5;
                inset = (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - d * d)));
            }
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, c);
        }
    }

    /** A rounded panel with a thin rounded border. */
    public static void borderedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int fill, int border) {
        roundedRect(ctx, x, y, w, h, radius, border);
        roundedRect(ctx, x + 1, y + 1, w - 2, h - 2, Math.max(0, radius - 1), fill);
    }

    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        int c = fade(color);
        ctx.fill(x, y, x + w, y + 1, c);
        ctx.fill(x, y + h - 1, x + w, y + h, c);
        ctx.fill(x, y, x + 1, y + h, c);
        ctx.fill(x + w - 1, y, x + w, y + h, c);
    }

    public static void toggle(DrawContext ctx, int x, int y, boolean on) {
        int w = 30;
        int h = 16;
        roundedRect(ctx, x, y, w, h, 8, on ? RoboticTheme.getAccentColor() : 0xFF3B3552);
        int k = h - 4;
        int kx = on ? x + w - k - 2 : x + 2;
        roundedRect(ctx, kx, y + 2, k, k, k / 2, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ textures

    /** Draws the whole texture scaled to w x h, tinted with the global alpha. */
    public static void texture(DrawContext ctx, Identifier id, int x, int y, int w, int h, int texW, int texH) {
        int tint = ((int) (alpha * 255.0f) << 24) | 0xFFFFFF;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, w, h, texW, texH, texW, texH, tint);
    }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
