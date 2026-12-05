package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class PotionEffectsModule extends RoboticModule {
    public PotionEffectsModule() {
        super("Potion Effects", "Lists active potion effects with time left.", true, false);
    }

    public List<String> getLines(MinecraftClient client) {
        List<String> lines = new ArrayList<>();
        if (client.player == null) return lines;
        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            String name = Text.translatable(effect.getTranslationKey()).getString();
            int duration = effect.getDuration();
            String time = duration < 0 ? "inf" : String.format("%d:%02d", duration / 1200, (duration / 20) % 60);
            lines.add(name + " " + (effect.getAmplifier() + 1) + "  " + time);
        }
        return lines;
    }
}
