package cz.robotic.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Small Robotic logo and tagline drawn on top of the vanilla title screen. */
public final class TitleBranding {
    private static final Identifier LOGO = Identifier.of("roboticclient", "textures/gui/logo.png");

    private TitleBranding() {}

    public static void render(DrawContext ctx) {
        RoboticDraw.roundedRect(ctx, 6, 6, 128, 40, 8, 0xB8120B24);
        ctx.fill(14, 6, 126, 7, RoboticTheme.getAccentColor());
        RoboticDraw.texture(ctx, LOGO, 12, 10, 32, 32, 256, 256);
        RoboticFont.draw(ctx, "Robotic Client", 50, 14, 0xFFFFFFFF);
        RoboticFont.draw(ctx, "v1.2.0", 50, 26, RoboticTheme.getAccentLight());
    }
}
