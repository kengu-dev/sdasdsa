package cz.robotic.client.module.modules;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ZoomModule extends RoboticModule {
    private boolean zoomActive = false;

    public ZoomModule() {
        super("Zoom", "Smoothly zooms camera with custom keybind.", false, true);
    }

    public boolean isZoomActive() {
        return isEnabled() && zoomActive;
    }

    public void setZoomActive(boolean zoomActive) {
        this.zoomActive = zoomActive;
    }

    public int getZoomKeyCode() {
        return RoboticConfig.DATA.zoomKeyCode;
    }

    public void setZoomKeyCode(int keyCode) {
        RoboticConfig.DATA.zoomKeyCode = keyCode;
        RoboticConfig.save();
    }

    public String getZoomKeyName() {
        int code = getZoomKeyCode();
        if (code == InputUtil.UNKNOWN_KEY.getCode()) return "NONE";
        String keyName = GLFW.glfwGetKeyName(code, 0);
        if (keyName != null && !keyName.isBlank()) {
            return keyName.toUpperCase();
        }
        return switch (code) {
            case GLFW.GLFW_KEY_LEFT_ALT -> "L-ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "R-ALT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "L-CTRL";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            default -> "KEY " + code;
        };
    }

    public float getZoomMultiplier() {
        return Math.max(1.5f, Math.min(12.0f, RoboticConfig.DATA.zoomMultiplier));
    }

    public void setZoomMultiplier(float multiplier) {
        RoboticConfig.DATA.zoomMultiplier = Math.max(1.5f, Math.min(12.0f, multiplier));
        RoboticConfig.save();
    }
}
