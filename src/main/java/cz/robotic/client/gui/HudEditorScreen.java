package cz.robotic.client.gui;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.hud.HudElement;
import cz.robotic.client.hud.HudOverlayRenderer;
import cz.robotic.client.sound.RoboticSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Drag HUD elements anywhere on screen. Right click resets one element, ESC goes back. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudElement dragging = null;
    private int grabX = 0;
    private int grabY = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    private Map<HudElement, int[]> layout() {
        return HudOverlayRenderer.layout(MinecraftClient.getInstance(), true, this.width, this.height);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        ctx.fill(0, 0, this.width, this.height, 0x77070412);

        // Dragging is driven by polling the mouse button so no extra input callbacks are needed.
        if (dragging != null) {
            boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (down) {
                int w = dragging.getWidth(client, true);
                int h = dragging.getHeight(client, true);
                int nx = Math.max(0, Math.min(this.width - w, mouseX - grabX));
                int ny = Math.max(0, Math.min(this.height - h, mouseY - grabY));
                RoboticConfig.DATA.hudPositions.put(dragging.getId(), new int[]{nx, ny});
            } else {
                RoboticConfig.save();
                RoboticSounds.drop();
                dragging = null;
            }
        }

        Map<HudElement, int[]> layout = layout();
        for (Map.Entry<HudElement, int[]> entry : layout.entrySet()) {
            HudElement element = entry.getKey();
            int[] r = entry.getValue();
            try {
                element.render(ctx, client, r[0], r[1], true);
            } catch (Throwable ignored) {
                // a broken element must never crash the editor
            }
            boolean hovered = RoboticDraw.inside(mouseX, mouseY, r[0], r[1], r[2], r[3]);
            int color = (element == dragging || hovered) ? RoboticTheme.getAccentLight() : 0x66FFFFFF;
            RoboticDraw.outline(ctx, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, color);
            if (hovered || element == dragging) {
                RoboticFont.draw(ctx, element.getId(), r[0], Math.max(0, r[1] - 11), 0xFFFFFFFF);
            }
        }

        int bx = this.width / 2;
        RoboticDraw.roundedRect(ctx, bx - 150, this.height - 44, 300, 32, 10, RoboticTheme.getPanelBg());
        drawCentered(ctx, "Drag elements to move them. Right click = reset one.", bx, this.height - 39, 0xFFFFFFFF);
        drawButton(ctx, bx - 142, this.height - 28, 90, 12, "Reset all", mouseX, mouseY);
        drawButton(ctx, bx + 52, this.height - 28, 90, 12, "Done", mouseX, mouseY);

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String label, int mx, int my) {
        boolean hov = RoboticDraw.inside(mx, my, x, y, w, h);
        RoboticDraw.roundedRect(ctx, x, y, w, h, 5, hov ? RoboticTheme.getAccentColor() : 0xFF2A1B4D);
        int tw = RoboticFont.width(label);
        RoboticFont.draw(ctx, label, x + (w - tw) / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private void drawCentered(DrawContext ctx, String text, int cx, int y, int color) {
        RoboticFont.draw(ctx, text, cx - RoboticFont.width(text) / 2, y, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int bx = this.width / 2;

        if (click.button() == 0) {
            if (RoboticDraw.inside(mx, my, bx - 142, this.height - 28, 90, 12)) {
                RoboticConfig.DATA.hudPositions.clear();
                RoboticConfig.save();
                RoboticSounds.click();
                return true;
            }
            if (RoboticDraw.inside(mx, my, bx + 52, this.height - 28, 90, 12)) {
                RoboticSounds.click();
                this.close();
                return true;
            }
        }

        List<Map.Entry<HudElement, int[]>> entries = new ArrayList<>(layout().entrySet());
        for (int i = entries.size() - 1; i >= 0; i--) {
            HudElement element = entries.get(i).getKey();
            int[] r = entries.get(i).getValue();
            if (!RoboticDraw.inside(mx, my, r[0], r[1], r[2], r[3])) continue;
            if (click.button() == 1) {
                RoboticConfig.DATA.hudPositions.remove(element.getId());
                RoboticConfig.save();
                RoboticSounds.click();
            } else if (click.button() == 0) {
                dragging = element;
                RoboticSounds.pick();
                grabX = (int) mx - r[0];
                grabY = (int) my - r[1];
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
