package cz.robotic.client.module;

import cz.robotic.client.RoboticClientMod;
import cz.robotic.client.module.modules.*;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModuleManager {
    private static final List<RoboticModule> MODULES = new ArrayList<>();
    private static final Set<String> BROKEN = new HashSet<>();

    private static FpsModule fpsModule;
    private static CpsModule cpsModule;
    private static CordsModule cordsModule;
    private static SpeedModule speedModule;
    private static PingModule pingModule;
    private static ClockModule clockModule;
    private static MemoryModule memoryModule;
    private static ServerModule serverModule;
    private static KeystrokesModule keystrokesModule;
    private static TntCountdownModule tntCountdownModule;
    private static ArmorHudModule armorHudModule;
    private static PotionEffectsModule potionEffectsModule;
    private static ItemCounterModule itemCounterModule;
    private static CompassModule compassModule;
    private static ZoomModule zoomModule;
    private static FovChangerModule fovChangerModule;
    private static LightningModule lightningModule;
    private static ToggleSprintModule toggleSprintModule;
    private static LowHealthModule lowHealthModule;
    private static DeathCoordsModule deathCoordsModule;
    private static EmotesModule emotesModule;

    public static void init() {
        MODULES.clear();
        fpsModule = add(new FpsModule());
        cpsModule = add(new CpsModule());
        cordsModule = add(new CordsModule());
        speedModule = add(new SpeedModule());
        pingModule = add(new PingModule());
        clockModule = add(new ClockModule());
        memoryModule = add(new MemoryModule());
        serverModule = add(new ServerModule());
        keystrokesModule = add(new KeystrokesModule());
        tntCountdownModule = add(new TntCountdownModule());
        armorHudModule = add(new ArmorHudModule());
        potionEffectsModule = add(new PotionEffectsModule());
        itemCounterModule = add(new ItemCounterModule());
        compassModule = add(new CompassModule());
        zoomModule = add(new ZoomModule());
        fovChangerModule = add(new FovChangerModule());
        lightningModule = add(new LightningModule());
        toggleSprintModule = add(new ToggleSprintModule());
        lowHealthModule = add(new LowHealthModule());
        deathCoordsModule = add(new DeathCoordsModule());
        emotesModule = add(new EmotesModule());
    }

    private static <T extends RoboticModule> T add(T module) {
        MODULES.add(module);
        return module;
    }

    public static List<RoboticModule> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    /** Ticks every enabled module. A module that throws is switched off for this session instead of crashing the game. */
    public static void onTick(MinecraftClient client) {
        for (RoboticModule module : MODULES) {
            if (!module.isEnabled() || BROKEN.contains(module.getName())) continue;
            try {
                module.onTick(client);
            } catch (Throwable t) {
                BROKEN.add(module.getName());
                RoboticClientMod.LOGGER.error("Module '{}' failed and was paused for this session", module.getName(), t);
            }
        }
    }

    public static FpsModule getFpsModule() { return fpsModule; }
    public static CpsModule getCpsModule() { return cpsModule; }
    public static CordsModule getCordsModule() { return cordsModule; }
    public static SpeedModule getSpeedModule() { return speedModule; }
    public static PingModule getPingModule() { return pingModule; }
    public static ClockModule getClockModule() { return clockModule; }
    public static MemoryModule getMemoryModule() { return memoryModule; }
    public static ServerModule getServerModule() { return serverModule; }
    public static KeystrokesModule getKeystrokesModule() { return keystrokesModule; }
    public static TntCountdownModule getTntCountdownModule() { return tntCountdownModule; }
    public static ArmorHudModule getArmorHudModule() { return armorHudModule; }
    public static PotionEffectsModule getPotionEffectsModule() { return potionEffectsModule; }
    public static ItemCounterModule getItemCounterModule() { return itemCounterModule; }
    public static CompassModule getCompassModule() { return compassModule; }
    public static ZoomModule getZoomModule() { return zoomModule; }
    public static FovChangerModule getFovChangerModule() { return fovChangerModule; }
    public static LightningModule getLightningModule() { return lightningModule; }
    public static ToggleSprintModule getToggleSprintModule() { return toggleSprintModule; }
    public static LowHealthModule getLowHealthModule() { return lowHealthModule; }
    public static DeathCoordsModule getDeathCoordsModule() { return deathCoordsModule; }
    public static EmotesModule getEmotesModule() { return emotesModule; }
}
