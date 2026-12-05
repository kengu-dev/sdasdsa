package cz.robotic.client.gui;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.RoboticClientMod;
import cz.robotic.client.emote.Emotes;
import cz.robotic.client.module.ModuleManager;
import cz.robotic.client.module.RoboticModule;
import cz.robotic.client.sound.RoboticSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * The Robotic menu (Right Shift). The panel is a fixed 640x380 design that is scaled to fit small windows.
 * It fades / scales in when opened, fades out when closed, and every interactive element plays a soft sound.
 */
public class RoboticMenuScreen extends Screen {
    private static final Identifier BG_TEX = Identifier.of("roboticclient", "textures/gui/menu_bg.png");
    private static final Identifier LOGO_TEX = Identifier.of("roboticclient", "textures/gui/logo_full.png");
    private static final Identifier CAPE_TEX = Identifier.of("roboticclient", "textures/cape/robotic_cape.png");

    private static final int PW = 640;
    private static final int PH = 380;
    private static final int SIDE_W = 150;
    private static final int TAB_H = 28;
    private static final int TAB_GAP = 4;
    private static final int TAB_Y0 = 104;
    private static final int ROW_H = 24;
    private static final int ROW_PITCH = 28;
    private static final int CARD_H = 86;
    private static final int CELL_H = 38;
    private static final int CELL_PITCH = 46;
    private static final int COLS = 3;
    private static final int ROWS = 4;
    private static final int PAGE_SIZE = COLS * ROWS;

    private static final long OPEN_MS = 260L;
    private static final long CLOSE_MS = 160L;
    private static final long TAB_MS = 180L;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFA1A1AA;
    private static final int LAVENDER = 0xFFC4B5FD;
    private static final int CARD_FILL = 0xCC140C2B;
    private static final int CARD_FILL_HOVER = 0xE6261654;

    // hit ids used for hover sounds
    private static final int HIT_NONE = -1;
    private static final int HIT_CLOSE = 90;
    private static final int HIT_HOME = 100;
    private static final int HIT_ROW = 200;
    private static final int HIT_CELL = 400;
    private static final int HIT_PREV = 450;
    private static final int HIT_NEXT = 451;

    private enum Tab {
        HOME("Home"), SETTINGS("Settings"), COSMETICS("Cosmetics"),
        MODIFICATIONS("Modifications"), MODULES("Modules"), ABOUT("About");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private Tab activeTab = Tab.HOME;
    private boolean listeningForZoomKey = false;
    private RoboticModule selectedModule = null;
    private boolean listeningForModuleKey = false;
    private int modulesPage = 0;

    private long animStart = -1L;
    private boolean closing = false;
    private long closeStart = 0L;
    private float closeFrom = 1.0f;
    private float lastProgress = 0.0f;
    private long tabChangeTime = 0L;
    private int hoverId = HIT_NONE;

    private float fit = 1.0f;
    private int px, py, cx, cy, cw;

    public RoboticMenuScreen() {
        super(Text.literal("Robotic Client Menu"));
    }

    // ------------------------------------------------------------------ geometry

    private void layout() {
        fit = Math.min(1.0f, Math.min((this.width - 16) / (float) PW, (this.height - 16) / (float) PH));
        px = this.width / 2 - PW / 2;
        py = this.height / 2 - PH / 2;
        cx = px + SIDE_W + 22;
        cy = py + 22;
        cw = PW - SIDE_W - 44;
    }

    /** Screen coordinates -> design coordinates (undoes the "fit to window" scale). */
    private double lx(double m) { return (m - this.width / 2.0) / fit + this.width / 2.0; }
    private double ly(double m) { return (m - this.height / 2.0) / fit + this.height / 2.0; }

    private int tabX() { return px + 12; }
    private int tabW() { return SIDE_W - 24; }
    private int tabY(int i) { return py + TAB_Y0 + i * (TAB_H + TAB_GAP); }
    private int closeX() { return px + PW - 36; }
    private int closeY() { return py + 14; }
    private int rowY(int i) { return cy + 34 + i * ROW_PITCH; }
    private int cardW() { return (cw - 3 * 10) / 4; }
    private int cardX(int i) { return cx + i * (cardW() + 10); }
    private int cardY() { return cy + 54; }
    private int cellW() { return (cw - (COLS - 1) * 8) / COLS; }
    private int cellX(int slot) { return cx + (slot % COLS) * (cellW() + 8); }
    private int cellY(int slot) { return cy + 34 + (slot / COLS) * CELL_PITCH; }
    private int pagerY() { return cy + 34 + ROWS * CELL_PITCH + 2; }
    private int pageCount() { return Math.max(1, (ModuleManager.getModules().size() + PAGE_SIZE - 1) / PAGE_SIZE); }

    private static float clamp01(float v) { return Math.max(0.0f, Math.min(1.0f, v)); }

    private static int accent() { return RoboticTheme.getAccentColor(); }

    // ------------------------------------------------------------------ open / close animation

    private float progress(long now) {
        if (closing) {
            float t = clamp01((now - closeStart) / (float) CLOSE_MS);
            return closeFrom * (1.0f - t * t * t);
        }
        float t = clamp01((now - animStart) / (float) OPEN_MS);
        float inv = 1.0f - t;
        return 1.0f - inv * inv * inv;
    }

    /** Starts the closing animation; the screen is removed a moment later in tick(). */
    public void requestClose() {
        if (closing) return;
        closing = true;
        closeStart = System.currentTimeMillis();
        closeFrom = Math.max(0.05f, lastProgress);
        RoboticSounds.menuClose();
    }

    @Override
    public void close() {
        requestClose();
    }

    @Override
    public void tick() {
        super.tick();
        if (closing && System.currentTimeMillis() - closeStart >= CLOSE_MS) {
            MinecraftClient.getInstance().setScreen(null);
        }
    }

    private void setTab(Tab tab) {
        if (tab == activeTab) return;
        activeTab = tab;
        listeningForZoomKey = false;
        tabChangeTime = System.currentTimeMillis();
        RoboticSounds.tabSwitch();
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void render(DrawContext ctx, int mouseXRaw, int mouseYRaw, float delta) {
        layout();
        long now = System.currentTimeMillis();
        if (animStart < 0L) animStart = now;
        float p = progress(now);
        lastProgress = p;
        int mouseX = (int) lx(mouseXRaw);
        int mouseY = (int) ly(mouseYRaw);

        boolean live = p > 0.98f && !closing;
        int hit = live ? hitId(mouseX, mouseY) : HIT_NONE;
        if (hit != hoverId) {
            if (hit != HIT_NONE) RoboticSounds.hover();
            hoverId = hit;
        }

        RoboticDraw.setAlpha(p);
        RoboticDraw.fill(ctx, 0, 0, this.width, this.height, 0x99070412);

        float scale = fit * (0.94f + 0.06f * p);
        ctx.getMatrices().pushMatrix();
        try {
            ctx.getMatrices().translate(this.width / 2.0f, this.height / 2.0f + (1.0f - p) * 14.0f);
            ctx.getMatrices().scale(scale, scale);
            ctx.getMatrices().translate(-this.width / 2.0f, -this.height / 2.0f);
            renderPanel(ctx, p, now);
        } finally {
            ctx.getMatrices().popMatrix();
            RoboticDraw.setAlpha(1.0f);
        }

        super.render(ctx, mouseXRaw, mouseYRaw, delta);
    }

    private void renderPanel(DrawContext ctx, float p, long now) {
        RoboticDraw.texture(ctx, BG_TEX, px, py, PW, PH, 1280, 760);
        RoboticDraw.texture(ctx, LOGO_TEX, px + (SIDE_W - 112) / 2, py + 16, 112, 76, 560, 378);

        // sidebar tabs
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            int ty = tabY(i);
            boolean selected = tabs[i] == activeTab;
            boolean hovered = hoverId == i;
            if (selected) {
                RoboticDraw.roundedRect(ctx, tabX(), ty, tabW(), TAB_H, 8, RoboticDraw.withAlpha(accent(), 0x5A));
                RoboticDraw.roundedRect(ctx, tabX() + 1, ty + 7, 3, TAB_H - 14, 1, accent());
            } else if (hovered) {
                RoboticDraw.roundedRect(ctx, tabX(), ty, tabW(), TAB_H, 8, 0x22FFFFFF);
            }
            RoboticFont.draw(ctx, tabs[i].label, tabX() + 16, ty + (TAB_H - 8) / 2,
                    selected || hovered ? WHITE : LAVENDER);
        }

        // profile row
        String name = currentPlayerName();
        RoboticDraw.roundedRect(ctx, px + 16, py + PH - 42, 22, 22, 11, accent());
        String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
        RoboticFont.drawCentered(ctx, initial, px + 27, py + PH - 42 + 7, WHITE);
        RoboticFont.draw(ctx, name, px + 46, py + PH - 42 + 7, WHITE);

        // close button
        boolean closeHover = hoverId == HIT_CLOSE;
        RoboticDraw.roundedRect(ctx, closeX(), closeY(), 22, 22, 7,
                closeHover ? RoboticDraw.withAlpha(accent(), 0xCC) : 0x40FFFFFF);
        RoboticFont.drawCentered(ctx, "X", closeX() + 11, closeY() + 7, WHITE);

        // content with a short slide/fade when the tab changes
        float tt = clamp01((now - tabChangeTime) / (float) TAB_MS);
        float te = 1.0f - (1.0f - tt) * (1.0f - tt) * (1.0f - tt);
        RoboticDraw.setAlpha(p * te);
        ctx.getMatrices().pushMatrix();
        try {
            ctx.getMatrices().translate((1.0f - te) * 10.0f, 0.0f);
            switch (activeTab) {
                case HOME -> renderHome(ctx);
                case SETTINGS -> renderSettings(ctx);
                case COSMETICS -> renderCosmetics(ctx);
                case MODIFICATIONS -> renderModifications(ctx);
                case MODULES -> renderModules(ctx);
                case ABOUT -> renderAbout(ctx);
            }
        } finally {
            ctx.getMatrices().popMatrix();
            RoboticDraw.setAlpha(p);
        }
    }

    // ------------------------------------------------------------------ shared widgets

    private void card(DrawContext ctx, int x, int y, int w, int h, boolean hovered) {
        RoboticDraw.borderedRect(ctx, x, y, w, h, 10,
                hovered ? CARD_FILL_HOVER : CARD_FILL,
                RoboticDraw.withAlpha(accent(), hovered ? 0xAA : 0x40));
    }

    private void heading(DrawContext ctx, String title) {
        RoboticFont.drawScaled(ctx, title, cx, cy - 2, WHITE, 1.7f);
        RoboticDraw.fill(ctx, cx, cy + 20, cx + 30, cy + 22, accent());
    }

    private void rowText(DrawContext ctx, int i, String label, String value) {
        boolean hov = hoverId == HIT_ROW + i;
        int y = rowY(i);
        card(ctx, cx, y, cw, ROW_H, hov);
        RoboticFont.draw(ctx, label, cx + 12, y + (ROW_H - 8) / 2, WHITE);
        RoboticFont.drawRight(ctx, value, cx + cw - 12, y + (ROW_H - 8) / 2, RoboticTheme.getAccentLight());
    }

    private void rowToggle(DrawContext ctx, int i, String label, boolean on) {
        boolean hov = hoverId == HIT_ROW + i;
        int y = rowY(i);
        card(ctx, cx, y, cw, ROW_H, hov);
        RoboticFont.draw(ctx, label, cx + 12, y + (ROW_H - 8) / 2, WHITE);
        RoboticDraw.toggle(ctx, cx + cw - 42, y + (ROW_H - 16) / 2, on);
    }

    // ------------------------------------------------------------------ tabs

    private void renderHome(DrawContext ctx) {
        RoboticFont.draw(ctx, "Welcome back,", cx, cy - 2, 0xFFD4D4D8);
        RoboticFont.drawScaled(ctx, currentPlayerName(), cx, cy + 10, RoboticTheme.getAccentLight(), 2.4f);
        RoboticFont.draw(ctx, "Have a great game!", cx, cy + 36, MUTED);

        String[] titles = {"FPS Boost", "Custom HUD", "Mods", "Themes"};
        String[] subs = {
                "Show live FPS",
                "Move your HUD",
                countEnabled() + " of " + ModuleManager.getModules().size() + " active",
                RoboticTheme.prettyName(RoboticConfig.DATA.accentTheme)
        };
        int y = cardY();
        int w = cardW();
        for (int i = 0; i < 4; i++) {
            int x = cardX(i);
            card(ctx, x, y, w, CARD_H, hoverId == HIT_HOME + i);
            RoboticFont.drawScaled(ctx, titles[i], x + 12, y + 12, WHITE, 1.25f);
            RoboticFont.draw(ctx, RoboticFont.trim(subs[i], w - 20), x + 12, y + 32, MUTED);
            int bottom = y + CARD_H - 26;
            if (i == 0) {
                RoboticDraw.toggle(ctx, x + 12, bottom, ModuleManager.getFpsModule().isEnabled());
            } else {
                RoboticFont.draw(ctx, ">", x + w - 18, bottom + 4, RoboticTheme.getAccentLight());
            }
        }

        int by = y + CARD_H + 12;
        card(ctx, cx, by, cw, 42, false);
        RoboticFont.drawScaled(ctx, "Robotic v1.2.0", cx + 14, by + 8, WHITE, 1.2f);
        RoboticFont.draw(ctx, "Built for Minecraft players. Press Right Shift to close.", cx + 14, by + 25, MUTED);
        RoboticDraw.roundedRect(ctx, cx + cw - 46, by + 8, 7, 26, 3, RoboticDraw.withAlpha(accent(), 0x99));
        RoboticDraw.roundedRect(ctx, cx + cw - 32, by + 8, 7, 26, 3, RoboticDraw.withAlpha(accent(), 0x55));
    }

    private static String currentPlayerName() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getSession() != null ? client.getSession().getUsername() : "Player";
    }

    private int countEnabled() {
        int n = 0;
        for (RoboticModule m : ModuleManager.getModules()) {
            if (m.isEnabled()) n++;
        }
        return n;
    }

    private void renderSettings(DrawContext ctx) {
        heading(ctx, "Settings");
        rowText(ctx, 0, "Color theme", RoboticTheme.prettyName(RoboticConfig.DATA.accentTheme));
        rowToggle(ctx, 1, "HUD background", RoboticConfig.DATA.showHudBackground);
        rowToggle(ctx, 2, "Menu sounds", RoboticConfig.DATA.soundsEnabled);
        rowToggle(ctx, 3, "Custom font", RoboticConfig.DATA.customFont);
        rowText(ctx, 4, "Zoom keybind",
                listeningForZoomKey ? "press a key..." : "[" + ModuleManager.getZoomModule().getZoomKeyName() + "]");
        rowText(ctx, 5, "Zoom multiplier", String.format("%.1fx", ModuleManager.getZoomModule().getZoomMultiplier()));
        rowText(ctx, 6, "Custom FOV", String.valueOf((int) ModuleManager.getFovChangerModule().getCustomFov()));
        rowText(ctx, 7, "Edit HUD layout", ">");
        rowText(ctx, 8, "Reset HUD layout", "");
    }

    private void renderCosmetics(DrawContext ctx) {
        heading(ctx, "Cosmetics");
        rowToggle(ctx, 0, "Robotic Neon Cape (menu preview)", RoboticConfig.DATA.capeEnabled);

        int top = rowY(0) + ROW_H + 14;
        RoboticDraw.texture(ctx, CAPE_TEX, cx, top, 70, 105, 128, 64);

        int ex = cx + 90;
        int colW = (cw - 90) / 2;
        RoboticFont.draw(ctx, "Chat emotes - type the code in chat", ex, top, RoboticTheme.getAccentLight());
        List<Emotes.Emote> all = Emotes.all();
        for (int i = 0; i < Math.min(16, all.size()); i++) {
            Emotes.Emote e = all.get(i);
            int x = ex + (i / 8) * colW;
            int y = top + 14 + (i % 8) * 12;
            RoboticFont.draw(ctx, RoboticFont.trim(e.code() + "  " + e.glyph(), colW - 6), x, y, WHITE);
        }
        RoboticFont.draw(ctx, "Emote wheel: press B in game (rebind in Controls)", cx, top + 118, MUTED);
        RoboticFont.draw(ctx, all.size() + " emotes available", cx, top + 130, MUTED);
    }

    private void renderModifications(DrawContext ctx) {
        heading(ctx, "Modifications");
        List<RoboticModule> modules = ModuleManager.getModules();
        int colW = cw / 2;
        int perCol = (modules.size() + 1) / 2;
        for (int i = 0; i < modules.size(); i++) {
            RoboticModule m = modules.get(i);
            int x = cx + (i / perCol) * colW;
            int y = cy + 36 + (i % perCol) * 18;
            RoboticDraw.roundedRect(ctx, x, y + 2, 6, 6, 3, m.isEnabled() ? accent() : 0xFF3F3A55);
            RoboticFont.draw(ctx, RoboticFont.trim(m.getName(), colW - 20), x + 14, y,
                    m.isEnabled() ? WHITE : MUTED);
        }
    }

    private void renderModules(DrawContext ctx) {
        heading(ctx, "Modules");
        List<RoboticModule> modules = ModuleManager.getModules();
        int start = modulesPage * PAGE_SIZE;
        String description = "Hover a module to see what it does.";
        for (int slot = 0; slot < PAGE_SIZE && start + slot < modules.size(); slot++) {
            RoboticModule m = modules.get(start + slot);
            int x = cellX(slot);
            int y = cellY(slot);
            int w = cellW();
            boolean hov = hoverId == HIT_CELL + slot;
            if (hov) description = m.getDescription();
            card(ctx, x, y, w, CELL_H, hov);
            RoboticFont.draw(ctx, RoboticFont.trim(m.getName(), w - 58), x + 12, y + (CELL_H - 8) / 2,
                    m.isEnabled() ? WHITE : MUTED);
            RoboticDraw.toggle(ctx, x + w - 42, y + (CELL_H - 16) / 2, m.isEnabled());
        }
        if (selectedModule != null) renderModuleSettings(ctx, selectedModule);

        int y = pagerY();
        card(ctx, cx, y, 64, 20, hoverId == HIT_PREV);
        card(ctx, cx + cw - 64, y, 64, 20, hoverId == HIT_NEXT);
        RoboticFont.drawCentered(ctx, "< Prev", cx + 32, y + 6, WHITE);
        RoboticFont.drawCentered(ctx, "Next >", cx + cw - 32, y + 6, WHITE);
        RoboticFont.drawCentered(ctx, "Page " + (modulesPage + 1) + " / " + pageCount(), cx + cw / 2, y + 6, MUTED);
        RoboticFont.draw(ctx, RoboticFont.trim(description, cw), cx, y + 30, RoboticTheme.getAccentLight());
        RoboticFont.draw(ctx, "Right-click a module to set its keybind.", cx, y + 42, MUTED);
    }

    private void renderModuleSettings(DrawContext ctx, RoboticModule module) {
        int x = cx + cw - 184;
        int y = cy + 36;
        card(ctx, x, y, 184, 72, false);
        RoboticFont.draw(ctx, RoboticFont.trim(module.getName() + " settings", 160), x + 10, y + 9, WHITE);
        int key = RoboticConfig.DATA.moduleKeyCodes.getOrDefault(module.getName(), -1);
        String keyName = listeningForModuleKey ? "Press a key..." : keyName(key);
        RoboticFont.draw(ctx, "Keybind: " + keyName, x + 10, y + 29, RoboticTheme.getAccentLight());
        RoboticFont.draw(ctx, "Click here to change", x + 10, y + 49, MUTED);
    }

    private static String keyName(int code) {
        if (code < 0) return "NONE";
        String name = GLFW.glfwGetKeyName(code, 0);
        return name == null ? "KEY " + code : name.toUpperCase();
    }

    private void renderAbout(DrawContext ctx) {
        heading(ctx, "About");
        RoboticFont.draw(ctx, "Robotic Client 1.2.0 for Minecraft 1.21.11 (Fabric)", cx, cy + 36, RoboticTheme.getAccentLight());
        RoboticFont.draw(ctx, "Clean HUD, a movable layout, emotes and QOL modules.", cx, cy + 54, MUTED);
        RoboticFont.draw(ctx, ModuleManager.getModules().size() + " modules, " + Emotes.all().size() + " chat emotes.", cx, cy + 72, MUTED);
        RoboticFont.draw(ctx, "Menu: Right Shift     Zoom: C     Emote wheel: B", cx, cy + 96, MUTED);
        RoboticFont.draw(ctx, "Font: Bebas Neue (SIL Open Font License).", cx, cy + 120, MUTED);
    }

    // ------------------------------------------------------------------ hit testing

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return RoboticDraw.inside(mx, my, x, y, w, h);
    }

    /** Identifies the clickable element under the mouse (used for hover sounds). */
    private int hitId(double mx, double my) {
        for (int i = 0; i < Tab.values().length; i++) {
            if (inside(mx, my, tabX(), tabY(i), tabW(), TAB_H)) return i;
        }
        if (inside(mx, my, closeX(), closeY(), 22, 22)) return HIT_CLOSE;

        switch (activeTab) {
            case HOME -> {
                for (int i = 0; i < 4; i++) {
                    if (inside(mx, my, cardX(i), cardY(), cardW(), CARD_H)) return HIT_HOME + i;
                }
            }
            case SETTINGS -> {
                for (int i = 0; i < 9; i++) {
                    if (inside(mx, my, cx, rowY(i), cw, ROW_H)) return HIT_ROW + i;
                }
            }
            case COSMETICS -> {
                if (inside(mx, my, cx, rowY(0), cw, ROW_H)) return HIT_ROW;
            }
            case MODULES -> {
                List<RoboticModule> modules = ModuleManager.getModules();
                int start = modulesPage * PAGE_SIZE;
                for (int slot = 0; slot < PAGE_SIZE && start + slot < modules.size(); slot++) {
                    if (inside(mx, my, cellX(slot), cellY(slot), cellW(), CELL_H)) return HIT_CELL + slot;
                }
                if (inside(mx, my, cx, pagerY(), 64, 20)) return HIT_PREV;
                if (inside(mx, my, cx + cw - 64, pagerY(), 64, 20)) return HIT_NEXT;
            }
            default -> { }
        }
        return HIT_NONE;
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (closing) return true;
        layout();
        double mx = lx(click.x());
        double my = ly(click.y());

        if (click.button() == 1 && activeTab == Tab.MODULES) {
            List<RoboticModule> modules = ModuleManager.getModules();
            int start = modulesPage * PAGE_SIZE;
            for (int slot = 0; slot < PAGE_SIZE && start + slot < modules.size(); slot++) {
                if (inside(mx, my, cellX(slot), cellY(slot), cellW(), CELL_H)) {
                    selectedModule = modules.get(start + slot);
                    listeningForModuleKey = false;
                    return true;
                }
            }
            int sx = cx + cw - 184;
            int sy = cy + 36;
            if (selectedModule != null && inside(mx, my, sx, sy, 184, 72)) {
                listeningForModuleKey = true;
                return true;
            }
            return true;
        }
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        if (inside(mx, my, closeX(), closeY(), 22, 22)) {
            requestClose();
            return true;
        }

        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            if (inside(mx, my, tabX(), tabY(i), tabW(), TAB_H)) {
                setTab(tabs[i]);
                return true;
            }
        }

        boolean handled = switch (activeTab) {
            case HOME -> handleHomeClick(mx, my);
            case SETTINGS -> handleSettingsClick(mx, my);
            case COSMETICS -> handleCosmeticsClick(mx, my);
            case MODULES -> handleModulesClick(mx, my);
            default -> false;
        };
        return handled || super.mouseClicked(click, doubled);
    }

    private boolean handleHomeClick(double mx, double my) {
        int y = cardY();
        int w = cardW();
        if (inside(mx, my, cardX(0), y, w, CARD_H)) {
            ModuleManager.getFpsModule().toggle();
            RoboticSounds.toggle(ModuleManager.getFpsModule().isEnabled());
            return true;
        }
        if (inside(mx, my, cardX(1), y, w, CARD_H)) {
            RoboticSounds.click();
            MinecraftClient.getInstance().setScreen(new HudEditorScreen(this));
            return true;
        }
        if (inside(mx, my, cardX(2), y, w, CARD_H)) {
            setTab(Tab.MODULES);
            return true;
        }
        if (inside(mx, my, cardX(3), y, w, CARD_H)) {
            cycleTheme();
            RoboticSounds.click();
            return true;
        }
        return false;
    }

    private boolean handleSettingsClick(double mx, double my) {
        for (int i = 0; i < 9; i++) {
            if (!inside(mx, my, cx, rowY(i), cw, ROW_H)) continue;
            switch (i) {
                case 0 -> {
                    cycleTheme();
                    RoboticSounds.click();
                }
                case 1 -> {
                    RoboticConfig.DATA.showHudBackground = !RoboticConfig.DATA.showHudBackground;
                    RoboticConfig.save();
                    RoboticSounds.toggle(RoboticConfig.DATA.showHudBackground);
                }
                case 2 -> {
                    RoboticConfig.DATA.soundsEnabled = !RoboticConfig.DATA.soundsEnabled;
                    RoboticConfig.save();
                    RoboticSounds.toggle(RoboticConfig.DATA.soundsEnabled);
                }
                case 3 -> {
                    RoboticConfig.DATA.customFont = !RoboticConfig.DATA.customFont;
                    RoboticConfig.save();
                    RoboticSounds.toggle(RoboticConfig.DATA.customFont);
                }
                case 4 -> {
                    listeningForZoomKey = true;
                    RoboticSounds.click();
                }
                case 5 -> {
                    float next = ModuleManager.getZoomModule().getZoomMultiplier() + 1.0f;
                    if (next > 8.0f) next = 2.0f;
                    ModuleManager.getZoomModule().setZoomMultiplier(next);
                    RoboticSounds.click();
                }
                case 6 -> {
                    float next = ModuleManager.getFovChangerModule().getCustomFov() + 10.0f;
                    if (next > 110.0f) next = 50.0f;
                    ModuleManager.getFovChangerModule().setCustomFov(next);
                    RoboticSounds.click();
                }
                case 7 -> {
                    RoboticSounds.click();
                    MinecraftClient.getInstance().setScreen(new HudEditorScreen(this));
                }
                default -> {
                    RoboticConfig.DATA.hudPositions.clear();
                    RoboticConfig.save();
                    RoboticSounds.click();
                }
            }
            return true;
        }
        return false;
    }

    private boolean handleCosmeticsClick(double mx, double my) {
        if (inside(mx, my, cx, rowY(0), cw, ROW_H)) {
            RoboticConfig.DATA.capeEnabled = !RoboticConfig.DATA.capeEnabled;
            RoboticConfig.save();
            RoboticSounds.toggle(RoboticConfig.DATA.capeEnabled);
            return true;
        }
        return false;
    }

    private boolean handleModulesClick(double mx, double my) {
        if (selectedModule != null) {
            int sx = cx + cw - 184;
            int sy = cy + 36;
            if (inside(mx, my, sx, sy, 184, 72)) {
                listeningForModuleKey = true;
                RoboticSounds.click();
                return true;
            }
        }
        List<RoboticModule> modules = ModuleManager.getModules();
        int start = modulesPage * PAGE_SIZE;
        for (int slot = 0; slot < PAGE_SIZE && start + slot < modules.size(); slot++) {
            if (inside(mx, my, cellX(slot), cellY(slot), cellW(), CELL_H)) {
                RoboticModule m = modules.get(start + slot);
                m.toggle();
                RoboticSounds.toggle(m.isEnabled());
                return true;
            }
        }
        if (inside(mx, my, cx, pagerY(), 64, 20)) {
            modulesPage = (modulesPage + pageCount() - 1) % pageCount();
            RoboticSounds.pageTurn();
            return true;
        }
        if (inside(mx, my, cx + cw - 64, pagerY(), 64, 20)) {
            modulesPage = (modulesPage + 1) % pageCount();
            RoboticSounds.pageTurn();
            return true;
        }
        return false;
    }

    private static void cycleTheme() {
        RoboticConfig.DATA.accentTheme = RoboticTheme.nextTheme(RoboticConfig.DATA.accentTheme);
        RoboticConfig.save();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (listeningForModuleKey && selectedModule != null) {
            int code = input.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : input.key();
            RoboticConfig.DATA.moduleKeyCodes.put(selectedModule.getName(), code);
            RoboticClientMod.setModuleKeyBinding(selectedModule.getName(), code);
            RoboticConfig.save();
            listeningForModuleKey = false;
            RoboticSounds.click();
            return true;
        }
        if (listeningForZoomKey) {
            if (input.key() != GLFW.GLFW_KEY_ESCAPE) {
                ModuleManager.getZoomModule().setZoomKeyCode(input.key());
                RoboticSounds.click();
            }
            listeningForZoomKey = false;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
