package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;

public class KeystrokesModule extends RoboticModule {
    public KeystrokesModule() {
        super("Keystrokes", "Displays pressed movement keys (W, A, S, D).", true, false);
    }

    public boolean isWPressed() { return MinecraftClient.getInstance().options.forwardKey.isPressed(); }
    public boolean isAPressed() { return MinecraftClient.getInstance().options.leftKey.isPressed(); }
    public boolean isSPressed() { return MinecraftClient.getInstance().options.backKey.isPressed(); }
    public boolean isDPressed() { return MinecraftClient.getInstance().options.rightKey.isPressed(); }
}
