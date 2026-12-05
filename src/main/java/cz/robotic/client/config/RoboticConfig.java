package cz.robotic.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import cz.robotic.client.RoboticClientMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class RoboticConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("robotic-client.json");

    public static class Data {
        public String username = "Kengu";
        public String accentTheme = "NEON_PURPLE";
        public boolean showHudBackground = true;
        public boolean soundsEnabled = true;
        public boolean customFont = true;
        public boolean capeEnabled = true;
        public Map<String, Boolean> enabledModules = new HashMap<>();
        public Map<String, Integer> moduleKeyCodes = new HashMap<>();
        /** Saved HUD element positions (GUI-scaled pixels): id -> {x, y}. Missing = automatic layout. */
        public Map<String, int[]> hudPositions = new HashMap<>();
        public int zoomKeyCode = 67;
        public float zoomMultiplier = 4.0f;
        public float customFov = 90.0f;
        public String lastDeath = "";
    }

    public static Data DATA = new Data();

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            setDefaults();
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Data loaded = GSON.fromJson(reader, Data.class);
            if (loaded != null) {
                DATA = loaded;
            }
        } catch (Exception e) {
            RoboticClientMod.LOGGER.warn("Failed to load config, using defaults: {}", e.getMessage());
            DATA = new Data();
        }
        setDefaults();
    }

    private static void setDefaults() {
        if (DATA.enabledModules == null) DATA.enabledModules = new HashMap<>();
        if (DATA.moduleKeyCodes == null) DATA.moduleKeyCodes = new HashMap<>();
        if (DATA.hudPositions == null) DATA.hudPositions = new HashMap<>();
        if (DATA.accentTheme == null) DATA.accentTheme = "NEON_PURPLE";
        if (DATA.username == null) DATA.username = "Kengu";
        if (DATA.lastDeath == null) DATA.lastDeath = "";
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(DATA, writer);
            }
        } catch (Exception e) {
            RoboticClientMod.LOGGER.warn("Failed to save config: {}", e.getMessage());
        }
    }
}
