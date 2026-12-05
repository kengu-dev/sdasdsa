package cz.robotic.client.emote;

import java.util.ArrayList;
import java.util.List;

/** Chat emotes: type the code (e.g. :heart:) in chat and it is replaced by the symbol. */
public final class Emotes {
    private Emotes() {}

    public record Emote(String code, String glyph, String label, boolean wheel) {}

    private static final List<Emote> ALL = new ArrayList<>();

    static {
        add(":heart:", "\u2764", "Heart", true);
        add(":star:", "\u2605", "Star", true);
        add(":gg:", "GG", "GG", true);
        add(":shrug:", "\u00AF\\_(\u30C4)_/\u00AF", "Shrug", true);
        add(":tableflip:", "(\u256F\u00B0\u25A1\u00B0)\u256F\uFE35 \u253B\u2501\u253B", "Table flip", true);
        add(":wave:", "o/", "Wave", true);
        add(":bear:", "\u0295\u2022\u1D25\u2022\u0294", "Bear", true);
        add(":skull:", "\u2620", "Skull", true);
        add(":smile:", "\u263A", "Smile", false);
        add(":sad:", "\u2639", "Sad", false);
        add(":check:", "\u2714", "Check", false);
        add(":cross:", "\u2716", "Cross", false);
        add(":sun:", "\u2600", "Sun", false);
        add(":cloud:", "\u2601", "Cloud", false);
        add(":snow:", "\u2744", "Snowflake", false);
        add(":music:", "\u266A", "Music", false);
        add(":bolt:", "\u26A1", "Lightning", false);
        add(":sword:", "\u2694", "Swords", false);
        add(":flower:", "\u273F", "Flower", false);
        add(":crown:", "\u265B", "Crown", false);
        add(":peace:", "\u262E", "Peace", false);
        add(":coffee:", "\u2615", "Coffee", false);
        add(":arrow:", "\u279C", "Arrow", false);
        add(":unflip:", "\u252C\u2500\u252C\u30CE( \u00BA _ \u00BA\u30CE)", "Unflip", false);
        add(":cool:", "(\u2310\u25A0_\u25A0)", "Cool", false);
        add(":happy:", "(\u2022\u203F\u2022)", "Happy", false);
    }

    private static void add(String code, String glyph, String label, boolean wheel) {
        ALL.add(new Emote(code, glyph, label, wheel));
    }

    public static List<Emote> all() {
        return ALL;
    }

    public static List<Emote> wheel() {
        List<Emote> out = new ArrayList<>();
        for (Emote e : ALL) {
            if (e.wheel()) out.add(e);
        }
        return out;
    }

    /** Replaces every :code: in the message with its symbol (case-insensitive). */
    public static String apply(String message) {
        if (message == null || message.indexOf(':') < 0) return message;
        String result = message;
        for (Emote e : ALL) {
            int idx = indexOfIgnoreCase(result, e.code());
            while (idx >= 0) {
                result = result.substring(0, idx) + e.glyph() + result.substring(idx + e.code().length());
                idx = indexOfIgnoreCase(result, e.code(), idx + e.glyph().length());
            }
        }
        return result;
    }

    private static int indexOfIgnoreCase(String haystack, String needle) {
        return indexOfIgnoreCase(haystack, needle, 0);
    }

    private static int indexOfIgnoreCase(String haystack, String needle, int from) {
        return haystack.toLowerCase().indexOf(needle.toLowerCase(), from);
    }
}
