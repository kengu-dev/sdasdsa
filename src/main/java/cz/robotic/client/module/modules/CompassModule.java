package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public class CompassModule extends RoboticModule {
    public CompassModule() {
        super("Compass", "A scrolling compass bar showing where you are facing.", true, false);
    }

    /** Heading in degrees: 0 = North, 90 = East, 180 = South, 270 = West. */
    public float getHeading(MinecraftClient client) {
        if (client.player == null) return 0.0f;
        return MathHelper.wrapDegrees(client.player.getYaw() + 180.0f) + 180.0f;
    }
}
