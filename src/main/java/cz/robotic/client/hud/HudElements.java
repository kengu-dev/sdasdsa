package cz.robotic.client.hud;

import cz.robotic.client.gui.RoboticDraw;
import cz.robotic.client.gui.RoboticFont;
import cz.robotic.client.gui.RoboticTheme;
import cz.robotic.client.hud.HudElement.Anchor;
import cz.robotic.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Registry of every HUD element plus their implementations. */
public final class HudElements {
    private static List<HudElement> all;

    private HudElements() {}

    public static List<HudElement> all() {
        if (all == null) all = build();
        return all;
    }

    private static List<HudElement> build() {
        List<HudElement> list = new ArrayList<>();
        list.add(new TextElement(ModuleManager.getCordsModule(), Anchor.LEFT, 22, 132,
                () -> ModuleManager.getCordsModule().getFormattedCoords(),
                () -> ModuleManager.getCordsModule().getFacingDirection(), "X: 0  Y: 64  Z: 0"));
        list.add(new TextElement(ModuleManager.getSpeedModule(), Anchor.LEFT, 20, 104,
                () -> ModuleManager.getSpeedModule().getSpeedText(), null, "0.00 b/s"));
        list.add(new TextElement(ModuleManager.getServerModule(), Anchor.LEFT, 20, 104,
                () -> ModuleManager.getServerModule().getText(), null, "Singleplayer"));
        list.add(new TextElement(ModuleManager.getDeathCoordsModule(), Anchor.LEFT, 20, 104,
                () -> ModuleManager.getDeathCoordsModule().getText(), null, "Death: 0 64 0 (Overworld)"));
        list.add(new TextElement(ModuleManager.getFpsModule(), Anchor.RIGHT, 20, 104,
                () -> ModuleManager.getFpsModule().getCurrentFps() + " FPS", null, "120 FPS"));
        list.add(new TextElement(ModuleManager.getCpsModule(), Anchor.RIGHT, 20, 104,
                () -> ModuleManager.getCpsModule().getLeftCps() + " | " + ModuleManager.getCpsModule().getRightCps() + " CPS",
                null, "0 | 0 CPS"));
        list.add(new TextElement(ModuleManager.getPingModule(), Anchor.RIGHT, 20, 104,
                () -> ModuleManager.getPingModule().getPingMs() + " ms", null, "42 ms"));
        list.add(new TextElement(ModuleManager.getClockModule(), Anchor.RIGHT, 20, 104,
                () -> ModuleManager.getClockModule().getTimeText(), null, "12:00:00"));
        list.add(new TextElement(ModuleManager.getMemoryModule(), Anchor.RIGHT, 20, 104,
                () -> ModuleManager.getMemoryModule().getMemoryText(), null, "1024 / 4096 MB"));
        list.add(new TextElement(ModuleManager.getTntCountdownModule(), Anchor.TOP_CENTER, 18, 96,
                () -> {
                    String fuse = ModuleManager.getTntCountdownModule().getNearestFuseText();
                    return fuse == null ? null : "TNT: " + fuse;
                }, null, "TNT: 3.5s"));
        list.add(new CompassElement());
        list.add(new KeystrokesElement());
        list.add(new ArmorElement());
        list.add(new LinesElement(ModuleManager.getPotionEffectsModule(), Anchor.LEFT_MIDDLE,
                c -> ModuleManager.getPotionEffectsModule().getLines(c),
                List.of("Speed 2  1:30", "Regeneration 1  0:45")));
        list.add(new LinesElement(ModuleManager.getItemCounterModule(), Anchor.RIGHT_MIDDLE,
                c -> ModuleManager.getItemCounterModule().getLines(c),
                List.of("Totems: 2", "Pearls: 16", "G-Apples: 5")));
        return list;
    }

    // ------------------------------------------------------------------ elements

    /** A single line of text in a rounded box, with an optional tag on the right. */
    private static final class TextElement extends HudElement {
        private final int height;
        private final int minWidth;
        private final Supplier<String> main;
        private final Supplier<String> tag;
        private final String previewText;

        TextElement(cz.robotic.client.module.RoboticModule module, Anchor anchor, int height, int minWidth,
                    Supplier<String> main, Supplier<String> tag, String previewText) {
            super(module, anchor);
            this.height = height;
            this.minWidth = minWidth;
            this.main = main;
            this.tag = tag;
            this.previewText = previewText;
        }

        private String text() {
            String s = main.get();
            return s == null ? previewText : s;
        }

        @Override
        public int getWidth(MinecraftClient c, boolean preview) {
            int w = RoboticFont.width(text()) + 16;
            String t = tag == null ? null : tag.get();
            if (t != null) w += RoboticFont.width(t) + 10;
            return Math.max(minWidth, w);
        }

        @Override
        public int getHeight(MinecraftClient c, boolean preview) { return height; }

        @Override
        public boolean hasContent(MinecraftClient c) { return main.get() != null; }

        @Override
        public void render(DrawContext ctx, MinecraftClient c, int x, int y, boolean preview) {
            int w = getWidth(c, preview);
            HudStyle.panel(ctx, x, y, w, height);
            RoboticFont.draw(ctx, text(), x + 8, y + (height - 8) / 2, RoboticTheme.getTextPrimary());
            String t = tag == null ? null : tag.get();
            if (t != null) {
                int tw = RoboticFont.width(t);
                RoboticFont.draw(ctx, t, x + w - tw - 8, y + (height - 8) / 2, RoboticTheme.getAccentLight());
            }
        }
    }

    private interface LineSource {
        List<String> get(MinecraftClient client);
    }

    /** Several lines of text in one box (potion effects, item counter). */
    private static final class LinesElement extends HudElement {
        private final LineSource source;
        private final List<String> previewLines;

        LinesElement(cz.robotic.client.module.RoboticModule module, Anchor anchor, LineSource source, List<String> previewLines) {
            super(module, anchor);
            this.source = source;
            this.previewLines = previewLines;
        }

        private List<String> lines(MinecraftClient c, boolean preview) {
            List<String> l = source.get(c);
            if (l.isEmpty() && preview) return previewLines;
            return l;
        }

        @Override
        public int getWidth(MinecraftClient c, boolean preview) {
            int w = 90;
            for (String s : lines(c, preview)) w = Math.max(w, RoboticFont.width(s) + 16);
            return w;
        }

        @Override
        public int getHeight(MinecraftClient c, boolean preview) {
            return Math.max(1, lines(c, preview).size()) * 12 + 8;
        }

        @Override
        public boolean hasContent(MinecraftClient c) { return !source.get(c).isEmpty(); }

        @Override
        public void render(DrawContext ctx, MinecraftClient c, int x, int y, boolean preview) {
            List<String> lines = lines(c, preview);
            HudStyle.panel(ctx, x, y, getWidth(c, preview), getHeight(c, preview));
            int ly = y + 5;
            for (String s : lines) {
                RoboticFont.draw(ctx, s, x + 8, ly, RoboticTheme.getTextPrimary());
                ly += 12;
            }
        }
    }

    private static final class KeystrokesElement extends HudElement {
        KeystrokesElement() { super(ModuleManager.getKeystrokesModule(), Anchor.BOTTOM_LEFT); }

        @Override public int getWidth(MinecraftClient c, boolean preview) { return 68; }
        @Override public int getHeight(MinecraftClient c, boolean preview) { return 42; }

        @Override
        public void render(DrawContext ctx, MinecraftClient c, int x, int y, boolean preview) {
            cell(ctx, c, x + 24, y, "W", ModuleManager.getKeystrokesModule().isWPressed());
            cell(ctx, c, x, y + 22, "A", ModuleManager.getKeystrokesModule().isAPressed());
            cell(ctx, c, x + 24, y + 22, "S", ModuleManager.getKeystrokesModule().isSPressed());
            cell(ctx, c, x + 48, y + 22, "D", ModuleManager.getKeystrokesModule().isDPressed());
        }

        private void cell(DrawContext ctx, MinecraftClient c, int x, int y, String label, boolean pressed) {
            RoboticDraw.roundedRect(ctx, x, y, 20, 20, 4, pressed ? RoboticTheme.getAccentColor() : HudStyle.BOX_BG);
            int tx = x + (20 - RoboticFont.width(label)) / 2;
            RoboticFont.draw(ctx, label, tx, y + 6, 0xFFFFFFFF);
        }
    }

    private static final class ArmorElement extends HudElement {
        private static final EquipmentSlot[] SLOTS = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };

        ArmorElement() { super(ModuleManager.getArmorHudModule(), Anchor.RIGHT_MIDDLE); }

        @Override public int getWidth(MinecraftClient c, boolean preview) { return 62; }
        @Override public int getHeight(MinecraftClient c, boolean preview) { return 4 * 20 - 2; }

        @Override
        public boolean hasContent(MinecraftClient c) {
            if (c.player == null) return false;
            for (EquipmentSlot slot : SLOTS) {
                if (!c.player.getEquippedStack(slot).isEmpty()) return true;
            }
            return false;
        }

        @Override
        public void render(DrawContext ctx, MinecraftClient c, int x, int y, boolean preview) {
            for (int i = 0; i < SLOTS.length; i++) {
                int sy = y + i * 20;
                RoboticDraw.roundedRect(ctx, x, sy, 62, 18, 5, HudStyle.BOX_BG);
                if (c.player == null) continue;
                ItemStack stack = c.player.getEquippedStack(SLOTS[i]);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, x + 1, sy + 1);
                if (stack.isDamageable()) {
                    int max = stack.getMaxDamage();
                    int left = max - stack.getDamage();
                    float pct = max <= 0 ? 1.0f : (float) left / max;
                    int color = pct > 0.5f ? 0xFF86EFAC : (pct > 0.25f ? 0xFFFDE047 : 0xFFF87171);
                    RoboticFont.draw(ctx, String.valueOf(left), x + 22, sy + 5, color);
                }
            }
        }
    }

    private static final class CompassElement extends HudElement {
        private static final String[] LABELS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        private static final int WIDTH = 140;

        CompassElement() { super(ModuleManager.getCompassModule(), Anchor.TOP_CENTER); }

        @Override public int getWidth(MinecraftClient c, boolean preview) { return WIDTH; }
        @Override public int getHeight(MinecraftClient c, boolean preview) { return 18; }

        @Override
        public void render(DrawContext ctx, MinecraftClient c, int x, int y, boolean preview) {
            HudStyle.panel(ctx, x, y, WIDTH, 18);
            float heading = ModuleManager.getCompassModule().getHeading(c);
            int centerX = x + WIDTH / 2;
            for (int i = 0; i < LABELS.length; i++) {
                float delta = MathHelper.wrapDegrees(i * 45.0f - heading);
                if (Math.abs(delta) > 60.0f) continue;
                int lx = centerX + Math.round(delta);
                boolean cardinal = i % 2 == 0;
                int tw = RoboticFont.width(LABELS[i]);
                RoboticFont.draw(ctx, LABELS[i], lx - tw / 2, y + 5,
                        cardinal ? RoboticTheme.getAccentLight() : RoboticTheme.getTextMuted());
            }
            ctx.fill(centerX - 1, y + 14, centerX + 1, y + 18, RoboticTheme.getAccentColor());
        }
    }
}
