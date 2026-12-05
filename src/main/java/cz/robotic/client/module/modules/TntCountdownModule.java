package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.math.Box;

import java.util.Comparator;
import java.util.List;

public class TntCountdownModule extends RoboticModule {
    public TntCountdownModule() {
        super("TNT Countdown", "Shows fuse countdown for nearby lit TNT entities.", true, true);
    }

    public String getNearestFuseText() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return null;
        Box box = client.player.getBoundingBox().expand(16.0);
        List<TntEntity> tnts = client.world.getEntitiesByClass(TntEntity.class, box, e -> e.isAlive());
        if (tnts.isEmpty()) return null;

        TntEntity nearest = tnts.stream()
                .min(Comparator.comparingDouble(e -> e.squaredDistanceTo(client.player)))
                .orElse(null);
        if (nearest == null) return null;

        float seconds = Math.max(0.0f, nearest.getFuse() / 20.0f);
        return String.format("%.1fs", seconds);
    }
}
