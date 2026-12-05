package cz.robotic.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/**
 * Applies Zoom and FOV Changer by smoothly adjusting the vanilla FOV option.
 * No mixin is needed. The player's original FOV is remembered and restored.
 */
public final class FovController {
    private static final int MIN_FOV = 30;
    private static final int MAX_FOV = 110;

    private static Integer originalFov = null;
    private static double current = 70.0;

    private FovController() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.options == null) return;
        if (ModuleManager.getZoomModule() == null || ModuleManager.getFovChangerModule() == null) return;

        SimpleOption<Integer> option = client.options.getFov();
        boolean zoom = ModuleManager.getZoomModule().isZoomActive();
        boolean custom = ModuleManager.getFovChangerModule().isEnabled();

        if (!zoom && !custom) {
            if (originalFov != null) {
                current += (originalFov - current) * 0.35;
                if (Math.abs(originalFov - current) < 0.6) {
                    option.setValue(originalFov);
                    originalFov = null;
                } else {
                    set(option, (int) Math.round(current));
                }
            }
            return;
        }

        if (originalFov == null) {
            originalFov = option.getValue();
            current = originalFov;
        }

        double base = custom ? ModuleManager.getFovChangerModule().getCustomFov() : originalFov;
        double target = zoom ? base / ModuleManager.getZoomModule().getZoomMultiplier() : base;
        current += (target - current) * 0.35;
        set(option, (int) Math.round(current));
    }

    /** Immediately puts the player's own FOV back (used on shutdown). */
    public static void forceRestore(MinecraftClient client) {
        if (client == null || client.options == null || originalFov == null) return;
        client.options.getFov().setValue(originalFov);
        originalFov = null;
    }

    private static void set(SimpleOption<Integer> option, int value) {
        int clamped = Math.max(MIN_FOV, Math.min(MAX_FOV, value));
        if (option.getValue() != clamped) option.setValue(clamped);
    }
}
