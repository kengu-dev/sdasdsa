package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class SpeedModule extends RoboticModule {
    public SpeedModule() {
        super("Speed", "Shows horizontal movement speed in blocks per second.", true, false);
    }

    public String getSpeedText() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return "0.00 b/s";
        Vec3d v = client.player.getVelocity();
        // Velocity is in blocks per tick; 20 ticks per second.
        double bps = Math.hypot(v.x, v.z) * 20.0;
        return String.format("%.2f b/s", bps);
    }
}
