package cz.robotic.client.hud;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.gui.RoboticDraw;
import cz.robotic.client.gui.RoboticTheme;
import net.minecraft.client.gui.DrawContext;

final class HudStyle {
    static final int BOX_BG = 0xB8120B24;

    private HudStyle() {}

    static void panel(DrawContext ctx, int x, int y, int w, int h) {
        if (!RoboticConfig.DATA.showHudBackground) return;
        RoboticDraw.roundedRect(ctx, x, y, w, h, 6, BOX_BG);
        ctx.fill(x + 6, y, x + w - 6, y + 1, RoboticTheme.getAccentColor());
    }
}
