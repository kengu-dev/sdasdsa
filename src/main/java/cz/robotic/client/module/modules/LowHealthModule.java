package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import cz.robotic.client.sound.RoboticSounds;
import net.minecraft.client.MinecraftClient;

public class LowHealthModule extends RoboticModule {
    private static final float THRESHOLD = 6.0f;
    private int heartbeatCooldown = 0;

    public LowHealthModule() {
        super("Low Health", "Red screen edges and a heartbeat when your health is low.", false, false);
    }

    /** 0 = healthy, up to 1 = nearly dead. */
    public float getIntensity(MinecraftClient client) {
        if (client.player == null) return 0.0f;
        float health = client.player.getHealth();
        if (health <= 0.0f || health > THRESHOLD) return 0.0f;
        return Math.max(0.25f, (THRESHOLD - health) / THRESHOLD);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (heartbeatCooldown > 0) heartbeatCooldown--;
        if (getIntensity(client) > 0.0f && heartbeatCooldown == 0) {
            RoboticSounds.heartbeat();
            heartbeatCooldown = 30;
        }
    }
}
