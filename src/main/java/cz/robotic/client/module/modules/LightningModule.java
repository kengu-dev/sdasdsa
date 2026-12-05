package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/**
 * Brightens the world by raising the gamma option while enabled.
 * The original gamma value is restored when the module is turned off.
 */
public class LightningModule extends RoboticModule {
    private static final double BOOST_GAMMA = 1.0;
    private double savedGamma = -1.0;

    public LightningModule() {
        super("Lightning", "Fullbright-style brightness boost (uses the gamma setting).", false, false);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (!enabled) restoreGamma();
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.options == null) return;
        SimpleOption<Double> gamma = client.options.getGamma();
        if (savedGamma < 0) savedGamma = gamma.getValue();
        if (gamma.getValue() != BOOST_GAMMA) gamma.setValue(BOOST_GAMMA);
    }

    /** Called when the game closes so the boosted value never ends up in options.txt. */
    public void restoreGamma() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (savedGamma >= 0 && client != null && client.options != null) {
            client.options.getGamma().setValue(savedGamma);
        }
        savedGamma = -1.0;
    }
}
