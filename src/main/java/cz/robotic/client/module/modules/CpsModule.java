package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsModule extends RoboticModule {
    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();
    private boolean prevLeft = false;
    private boolean prevRight = false;

    public CpsModule() {
        super("CPS", "Left and right clicks per second.", true, true);
    }

    /** Called every rendered frame (no mixin needed): detects new button presses. */
    public void poll(MinecraftClient client) {
        if (!isEnabled()) return;
        if (client == null || client.getWindow() == null || client.currentScreen != null) {
            prevLeft = false;
            prevRight = false;
            return;
        }
        long handle = client.getWindow().getHandle();
        boolean left = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (left && !prevLeft) leftClicks.addLast(System.currentTimeMillis());
        if (right && !prevRight) rightClicks.addLast(System.currentTimeMillis());
        prevLeft = left;
        prevRight = right;
    }

    public int getLeftCps() {
        prune(leftClicks);
        return leftClicks.size();
    }

    public int getRightCps() {
        prune(rightClicks);
        return rightClicks.size();
    }

    private void prune(Deque<Long> queue) {
        long now = System.currentTimeMillis();
        while (!queue.isEmpty() && now - queue.peekFirst() > 1000L) {
            queue.pollFirst();
        }
    }
}
