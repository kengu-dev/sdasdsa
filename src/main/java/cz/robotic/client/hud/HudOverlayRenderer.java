package cz.robotic.client.hud;

import cz.robotic.client.RoboticClientMod;
import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.gui.HudEditorScreen;
import cz.robotic.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class HudOverlayRenderer {
    private static final Set<String> BROKEN = new HashSet<>();
    private static final Map<HudElement, int[]> LAYOUT = new LinkedHashMap<>();
    private static final Map<HudElement, int[]> BOUNDS = new LinkedHashMap<>();

    public static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null) return;

        try {
            ModuleManager.getCpsModule().poll(client);
        } catch (Throwable t) {
            RoboticClientMod.LOGGER.error("CPS polling failed", t);
        }

        if (client.options.hudHidden || client.currentScreen instanceof HudEditorScreen) return;

        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();

        Map<HudElement, int[]> layout = layout(client, false, sw, sh);
        for (Map.Entry<HudElement, int[]> entry : layout.entrySet()) {
            HudElement element = entry.getKey();
            if (BROKEN.contains(element.getId())) continue;
            int[] r = entry.getValue();
            try {
                element.render(ctx, client, r[0], r[1], false);
            } catch (Throwable t) {
                BROKEN.add(element.getId());
                RoboticClientMod.LOGGER.error("HUD element '{}' failed and was hidden for this session", element.getId(), t);
            }
        }

        try {
            renderLowHealth(ctx, client, sw, sh);
        } catch (Throwable t) {
            RoboticClientMod.LOGGER.error("Low health overlay failed", t);
        }
    }

    /**
     * Computes {x, y, width, height} for every visible element. Elements the user never moved
     * are stacked automatically along their anchor; moved elements use their saved position.
     */
    public static Map<HudElement, int[]> layout(MinecraftClient client, boolean preview, int sw, int sh) {
        // Reuse the layout map and bounds arrays; HUD layout runs every rendered frame.
        Map<HudElement, int[]> out = LAYOUT;
        out.clear();
        int leftY = 8;
        int rightY = 8;
        int centerY = 8;
        for (HudElement element : HudElements.all()) {
            if (!element.getModule().isEnabled()) continue;
            if (!preview && !element.hasContent(client)) continue;
            int w = element.getWidth(client, preview);
            int h = element.getHeight(client, preview);
            int x;
            int y;
            int[] saved = RoboticConfig.DATA.hudPositions.get(element.getId());
            if (saved != null && saved.length == 2) {
                x = Math.max(0, Math.min(sw - w, saved[0]));
                y = Math.max(0, Math.min(sh - h, saved[1]));
            } else {
                switch (element.getAnchor()) {
                    case LEFT -> { x = 8; y = leftY; leftY += h + 4; }
                    case RIGHT -> { x = sw - 8 - w; y = rightY; rightY += h + 4; }
                    case TOP_CENTER -> { x = (sw - w) / 2; y = centerY; centerY += h + 4; }
                    case BOTTOM_LEFT -> { x = 8; y = sh - 8 - h - 40; }
                    case LEFT_MIDDLE -> { x = 8; y = sh / 2 - h / 2; }
                    default -> { x = sw - 8 - w; y = sh / 2 - h / 2; }
                }
            }
            int[] bounds = BOUNDS.computeIfAbsent(element, ignored -> new int[4]);
            bounds[0] = x;
            bounds[1] = y;
            bounds[2] = w;
            bounds[3] = h;
            out.put(element, bounds);
        }
        return out;
    }

    private static void renderLowHealth(DrawContext ctx, MinecraftClient client, int sw, int sh) {
        if (!ModuleManager.getLowHealthModule().isEnabled()) return;
        float intensity = ModuleManager.getLowHealthModule().getIntensity(client);
        if (intensity <= 0.0f) return;
        double pulse = 0.75 + 0.25 * Math.sin(System.currentTimeMillis() / 220.0);
        int alpha = (int) (105 * intensity * pulse);
        if (alpha <= 0) return;
        int color = (alpha << 24) | 0xCC0000;
        int edge = Math.max(2, Math.min(18, (int) (18 * intensity)));
        ctx.fill(0, 0, sw, edge, color);
        ctx.fill(0, sh - edge, sw, sh, color);
        ctx.fill(0, edge, edge, sh - edge, color);
        ctx.fill(sw - edge, edge, sw, sh - edge, color);
    }
}
