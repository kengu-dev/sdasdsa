package cz.robotic.client.module.modules;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.module.RoboticModule;

public class FovChangerModule extends RoboticModule {
    public FovChangerModule() {
        super("FOV Changer", "Overrides camera FOV with a custom value.", false, false);
    }

    public float getCustomFov() {
        return Math.max(30.0f, Math.min(130.0f, RoboticConfig.DATA.customFov));
    }

    public void setCustomFov(float fov) {
        RoboticConfig.DATA.customFov = Math.max(30.0f, Math.min(130.0f, fov));
        RoboticConfig.save();
    }
}
