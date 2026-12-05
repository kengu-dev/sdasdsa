package cz.robotic.client.module;

import cz.robotic.client.config.RoboticConfig;
import net.minecraft.client.MinecraftClient;

public abstract class RoboticModule {
    private final String name;
    private final String description;
    private final boolean hudModule;
    private boolean enabled;

    protected RoboticModule(String name, String description, boolean hudModule, boolean defaultEnabled) {
        this.name = name;
        this.description = description;
        this.hudModule = hudModule;
        this.enabled = RoboticConfig.DATA.enabledModules.getOrDefault(name, defaultEnabled);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isHudModule() {
        return hudModule;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        RoboticConfig.DATA.enabledModules.put(this.name, enabled);
        RoboticConfig.save();
    }

    public void toggle() {
        setEnabled(!this.enabled);
    }

    public void onTick(MinecraftClient client) {
    }
}
