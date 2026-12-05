package cz.robotic.client.gui;

import cz.robotic.client.config.RoboticConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Text helpers that render with the bundled Bebas Neue font (roboticclient:bebas).
 * Characters the font does not have (symbols, emotes) fall back to the default Minecraft font.
 * The font can be switched off in Settings; every method then uses plain Minecraft text.
 */
public final class RoboticFont {
    public static final Identifier FONT_ID = Identifier.of("roboticclient", "bebas");
    private static final Style STYLE = Style.EMPTY.withFont(new StyleSpriteSource.Font(FONT_ID));

    /** Vertical tweak in pixels applied to every line, handy when fine-tuning the font alignment. */
    private static final int DY = 0;

    private RoboticFont() {}

    private static Text text(String s) {
        if (!RoboticConfig.DATA.customFont) return Text.literal(s);
        return Text.literal(s).setStyle(STYLE);
    }

    public static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text(s));
    }

    /** Cuts the string (adding nothing) until it fits into maxWidth pixels. */
    public static String trim(String s, int maxWidth) {
        String out = s;
        while (out.length() > 1 && width(out) > maxWidth) {
            out = out.substring(0, out.length() - 1);
        }
        return out;
    }

    public static void draw(DrawContext ctx, String s, int x, int y, int color) {
        int c = RoboticDraw.fade(color);
        if ((c >>> 24) < 8) return; // near-transparent text would otherwise be drawn fully opaque
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text(s), x, y + DY, c);
    }

    public static void drawCentered(DrawContext ctx, String s, int centerX, int y, int color) {
        draw(ctx, s, centerX - width(s) / 2, y, color);
    }

    public static void drawRight(DrawContext ctx, String s, int rightX, int y, int color) {
        draw(ctx, s, rightX - width(s), y, color);
    }

    public static int widthScaled(String s, float scale) {
        return Math.round(width(s) * scale);
    }

    public static void drawScaled(DrawContext ctx, String s, int x, int y, int color, float scale) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) x, (float) y);
        ctx.getMatrices().scale(scale, scale);
        draw(ctx, s, 0, 0, color);
        ctx.getMatrices().popMatrix();
    }
}
