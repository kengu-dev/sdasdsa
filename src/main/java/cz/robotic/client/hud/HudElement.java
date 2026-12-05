package cz.robotic.client.hud;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** One movable block on the in-game HUD, owned by a module. */
public abstract class HudElement {
    public enum Anchor { LEFT, RIGHT, TOP_CENTER, BOTTOM_LEFT, LEFT_MIDDLE, RIGHT_MIDDLE }

    private final RoboticModule module;
    private final Anchor anchor;

    protected HudElement(RoboticModule module, Anchor anchor) {
        this.module = module;
        this.anchor = anchor;
    }

    public final String getId() { return module.getName(); }
    public final RoboticModule getModule() { return module; }
    public final Anchor getAnchor() { return anchor; }

    public abstract int getWidth(MinecraftClient client, boolean preview);
    public abstract int getHeight(MinecraftClient client, boolean preview);
    public abstract void render(DrawContext ctx, MinecraftClient client, int x, int y, boolean preview);

    /** False when there is nothing to show right now (the HUD skips the element; the editor still shows it). */
    public boolean hasContent(MinecraftClient client) { return true; }
}
