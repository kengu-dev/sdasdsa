package cz.robotic.client.gui;

import cz.robotic.client.emote.Emotes;
import cz.robotic.client.sound.RoboticSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Radial emote picker: click an emote to send it to chat. */
public class EmoteWheelScreen extends Screen {
    private static final int SLOT_W = 86;
    private static final int SLOT_H = 24;
    private static final int RADIUS = 84;

    private static final int PAGE_SIZE = 8;
    private final List<Emotes.Emote> emotes = Emotes.all();
    private int page;

    public EmoteWheelScreen() {
        super(Text.literal("Emote Wheel"));
    }

    private int slotX(int i) {
        double angle = -Math.PI / 2 + i * (2 * Math.PI / PAGE_SIZE);
        return this.width / 2 + (int) Math.round(Math.cos(angle) * RADIUS * 1.25) - SLOT_W / 2;
    }

    private int slotY(int i) {
        double angle = -Math.PI / 2 + i * (2 * Math.PI / PAGE_SIZE);
        return this.height / 2 + (int) Math.round(Math.sin(angle) * RADIUS) - SLOT_H / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x88070412);
        int cx = this.width / 2;
        int cy = this.height / 2;

        RoboticDraw.roundedRect(ctx, cx - 34, cy - 16, 68, 32, 12, RoboticTheme.getPanelBg());
        String title = "Emotes";
        RoboticFont.draw(ctx, title, cx - RoboticFont.width(title) / 2, cy - 4, RoboticTheme.getAccentLight());

        Emotes.Emote hovered = null;
        int start = page * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE && start + i < emotes.size(); i++) {
            int x = slotX(i);
            int y = slotY(i);
            boolean hov = RoboticDraw.inside(mouseX, mouseY, x, y, SLOT_W, SLOT_H);
            if (hov) hovered = emotes.get(start + i);
            RoboticDraw.roundedRect(ctx, x, y, SLOT_W, SLOT_H, 8, hov ? RoboticTheme.getAccentColor() : RoboticTheme.getPanelBg());
            String label = emotes.get(start + i).label();
            RoboticFont.draw(ctx, label, x + (SLOT_W - RoboticFont.width(label)) / 2, y + (SLOT_H - 8) / 2, 0xFFFFFFFF);
        }

        int pages = (emotes.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        String pageLabel = "<     " + (page + 1) + " / " + pages + "     >";
        RoboticDraw.roundedRect(ctx, cx - 52, cy + 112, 104, 22, 8, RoboticTheme.getPanelBg());
        RoboticFont.draw(ctx, pageLabel, cx - RoboticFont.width(pageLabel) / 2, cy + 119, 0xFFFFFFFF);

        if (hovered != null) {
            String glyph = hovered.glyph();
            int w = RoboticFont.width(glyph) + 20;
            RoboticDraw.roundedRect(ctx, cx - w / 2, cy + RADIUS + 36, w, 22, 8, RoboticTheme.getPanelBg());
            RoboticFont.draw(ctx, glyph, cx - RoboticFont.width(glyph) / 2, cy + RADIUS + 43, 0xFFFFFFFF);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int start = page * PAGE_SIZE;
            for (int i = 0; i < PAGE_SIZE && start + i < emotes.size(); i++) {
                if (RoboticDraw.inside(click.x(), click.y(), slotX(i), slotY(i), SLOT_W, SLOT_H)) {
                    send(emotes.get(start + i));
                    return true;
                }
            }
            if (click.y() >= height / 2.0 + 112 && click.y() <= height / 2.0 + 134
                    && Math.abs(click.x() - width / 2.0) <= 52) {
                int pages = (emotes.size() + PAGE_SIZE - 1) / PAGE_SIZE;
                page = click.x() < width / 2.0 ? (page + pages - 1) % pages : (page + 1) % pages;
                return true;
            }
            this.close();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int pages = (emotes.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        if (input.key() == GLFW.GLFW_KEY_RIGHT) { page = (page + 1) % pages; return true; }
        if (input.key() == GLFW.GLFW_KEY_LEFT) { page = (page + pages - 1) % pages; return true; }
        return super.keyPressed(input);
    }

    private void send(Emotes.Emote emote) {
        MinecraftClient client = MinecraftClient.getInstance();
        this.close();
        if (client.player != null && client.player.networkHandler != null) {
            client.player.networkHandler.sendChatMessage(emote.glyph());
            RoboticSounds.emote();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
