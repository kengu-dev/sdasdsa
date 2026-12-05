package cz.robotic.client.module.modules;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class DeathCoordsModule extends RoboticModule {
    private boolean wasAlive = true;

    public DeathCoordsModule() {
        super("Death Coords", "Remembers where you died and prints the coordinates in chat.", true, false);
    }

    /** Text for the HUD, or null when no death has been recorded yet. */
    public String getText() {
        String saved = RoboticConfig.DATA.lastDeath;
        if (saved == null || saved.isEmpty()) return null;
        return "Death: " + saved;
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            wasAlive = true;
            return;
        }
        boolean alive = client.player.isAlive();
        if (!alive && wasAlive) {
            int x = MathHelper.floor(client.player.getX());
            int y = MathHelper.floor(client.player.getY());
            int z = MathHelper.floor(client.player.getZ());
            String dim = prettyDimension(client.world.getRegistryKey().getValue().getPath());
            String text = x + " " + y + " " + z + " (" + dim + ")";
            RoboticConfig.DATA.lastDeath = text;
            RoboticConfig.save();
            client.player.sendMessage(Text.literal("\u00A7d[Robotic] \u00A7fYou died at \u00A7e" + text), false);
        }
        wasAlive = alive;
    }

    private static String prettyDimension(String path) {
        return switch (path) {
            case "overworld" -> "Overworld";
            case "the_nether" -> "Nether";
            case "the_end" -> "End";
            default -> path;
        };
    }
}
