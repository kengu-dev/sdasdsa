package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;

public class FpsModule extends RoboticModule {
    public FpsModule() {
        super("FPS", "Displays real-time client FPS.", true, true);
    }

    public int getCurrentFps() {
        return MinecraftClient.getInstance().getCurrentFps();
    }
}
