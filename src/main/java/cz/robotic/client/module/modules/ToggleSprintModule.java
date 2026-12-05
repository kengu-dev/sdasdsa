package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;

public class ToggleSprintModule extends RoboticModule {
    public ToggleSprintModule() {
        super("Toggle Sprint", "Sprints automatically while you walk forward.", false, false);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;
        boolean forward = client.options.forwardKey.isPressed();
        if (forward
                && !client.player.isSneaking()
                && !client.player.isUsingItem()
                && !client.player.horizontalCollision
                && client.player.getHungerManager().getFoodLevel() > 6) {
            client.player.setSprinting(true);
        }
    }
}
