package cz.robotic.client.gui;

import cz.robotic.client.config.RoboticConfig;

public class RoboticTheme {
    public static final String[] THEMES = {
            "NEON_PURPLE", "ELECTRIC_CYAN", "NEON_VIOLET", "SUNSET_ORANGE", "MINT_GREEN", "CRIMSON_RED", "SAKURA_PINK"
    };

    public static int getAccentColor() {
        return switch (RoboticConfig.DATA.accentTheme) {
            case "ELECTRIC_CYAN" -> 0xFF06B6D4;
            case "NEON_VIOLET" -> 0xFFC084FC;
            case "SUNSET_ORANGE" -> 0xFFF97316;
            case "MINT_GREEN" -> 0xFF10B981;
            case "CRIMSON_RED" -> 0xFFEF4444;
            case "SAKURA_PINK" -> 0xFFEC4899;
            default -> 0xFF8B5CF6;
        };
    }

    /** Lighter variant of the accent colour used for highlighted text. */
    public static int getAccentLight() {
        int c = getAccentColor();
        int r = ((c >> 16) & 0xFF);
        int g = ((c >> 8) & 0xFF);
        int b = (c & 0xFF);
        r = r + (255 - r) / 2;
        g = g + (255 - g) / 2;
        b = b + (255 - b) / 2;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static String nextTheme(String current) {
        for (int i = 0; i < THEMES.length; i++) {
            if (THEMES[i].equals(current)) return THEMES[(i + 1) % THEMES.length];
        }
        return THEMES[0];
    }

    public static String prettyName(String theme) {
        String s = theme.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static int getPanelBg() {
        return 0xE0110B22;
    }

    public static int getCardBg() {
        return 0xCC1B1234;
    }

    public static int getTextPrimary() {
        return 0xFFF8FAFC;
    }

    public static int getTextMuted() {
        return 0xFFA1A1AA;
    }
}
