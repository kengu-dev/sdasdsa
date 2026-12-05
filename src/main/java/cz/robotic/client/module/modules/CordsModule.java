package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public class CordsModule extends RoboticModule {
    public CordsModule() {
        super("Cords", "Shows X, Y, Z coordinates and cardinal facing direction.", true, true);
    }

    public String getFormattedCoords() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return "X: 0  Y: 0  Z: 0";
        int x = MathHelper.floor(client.player.getX());
        int y = MathHelper.floor(client.player.getY());
        int z = MathHelper.floor(client.player.getZ());
        return String.format("X: %d  Y: %d  Z: %d", x, y, z);
    }

    public String getFacingDirection() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return "N";
        float yaw = MathHelper.wrapDegrees(client.player.getYaw());
        if (yaw >= -22.5f && yaw < 22.5f) return "S";
        if (yaw >= 22.5f && yaw < 67.5f) return "SW";
        if (yaw >= 67.5f && yaw < 112.5f) return "W";
        if (yaw >= 112.5f && yaw < 157.5f) return "NW";
        if (yaw >= 157.5f || yaw < -157.5f) return "N";
        if (yaw >= -157.5f && yaw < -112.5f) return "NE";
        if (yaw >= -112.5f && yaw < -67.5f) return "E";
        return "SE";
    }
}
