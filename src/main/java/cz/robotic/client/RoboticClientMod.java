package cz.robotic.client;

import cz.robotic.client.config.RoboticConfig;
import cz.robotic.client.gui.EmoteWheelScreen;
import cz.robotic.client.gui.RoboticMenuScreen;
import cz.robotic.client.gui.TitleBranding;
import cz.robotic.client.hud.HudOverlayRenderer;
import cz.robotic.client.module.FovController;
import cz.robotic.client.module.ModuleManager;
import cz.robotic.client.module.modules.ZoomModule;
import cz.robotic.client.sound.RoboticSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class RoboticClientMod implements ClientModInitializer {
    public static final String MOD_ID = "roboticclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("RoboticClient");

    private static KeyBinding openMenuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding emoteKey;
    private static boolean prevZoomActive = false;
    private static boolean tickFailed = false;
    private static final Map<String, KeyBinding> moduleKeys = new LinkedHashMap<>();

    @Override
    public void onInitializeClient() {
        RoboticConfig.load();
        ModuleManager.init();

        for (var module : ModuleManager.getModules()) {
            int code = RoboticConfig.DATA.moduleKeyCodes.getOrDefault(module.getName(), InputUtil.UNKNOWN_KEY.getCode());
            KeyBinding binding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.roboticclient.module." + module.getName().toLowerCase().replace(' ', '_'),
                    InputUtil.Type.KEYSYM, code, KeyBinding.Category.MISC));
            moduleKeys.put(module.getName(), binding);
        }

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.roboticclient.right_shift", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.roboticclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));
        emoteKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.roboticclient.emotes", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> HudOverlayRenderer.render(drawContext));

        // Chat emotes: replaces :heart: style codes in outgoing chat messages.
        ClientSendMessageEvents.MODIFY_CHAT.register(message -> ModuleManager.getEmotesModule().apply(message));

        // Logo on the title screen (drawn on top, no mixin needed).
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, drawContext, mouseX, mouseY, tickDelta) -> TitleBranding.render(drawContext));
            }
        });

        // Never leave boosted gamma / zoomed FOV in the saved options file.
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            FovController.forceRestore(client);
            ModuleManager.getLightningModule().restoreGamma();
        });

        LOGGER.info("Robotic Client initialized with {} modules.", ModuleManager.getModules().size());
    }

    private void onClientTick(MinecraftClient client) {
        if (client == null || tickFailed) return;
        try {
            tick(client);
        } catch (Throwable t) {
            tickFailed = true;
            LOGGER.error("Robotic Client tick failed; client logic paused to avoid a crash", t);
        }
    }

    private void tick(MinecraftClient client) {
        ModuleManager.onTick(client);
        for (var entry : moduleKeys.entrySet()) {
            while (entry.getValue().wasPressed()) {
                for (var module : ModuleManager.getModules()) {
                    if (module.getName().equals(entry.getKey())) { module.toggle(); break; }
                }
            }
        }
        FovController.tick(client);

        ZoomModule zoomModule = ModuleManager.getZoomModule();
        if (zoomModule != null) {
            int configuredKey = zoomModule.getZoomKeyCode();
            boolean pressed = (configuredKey != InputUtil.UNKNOWN_KEY.getCode() && InputUtil.isKeyPressed(client.getWindow(), configuredKey))
                    || zoomKey.isPressed();
            boolean nowActive = pressed && client.player != null && client.currentScreen == null;
            zoomModule.setZoomActive(nowActive);
            if (nowActive != prevZoomActive) {
                if (nowActive) RoboticSounds.zoomIn(); else RoboticSounds.zoomOut();
                prevZoomActive = nowActive;
            }
        }

        while (openMenuKey.wasPressed()) {
            if (client.player != null && client.world != null) {
                if (client.currentScreen instanceof RoboticMenuScreen menu) {
                    menu.requestClose();
                } else if (client.currentScreen == null) {
                    client.setScreen(new RoboticMenuScreen());
                    RoboticSounds.menuOpen();
                }
            }
        }

        while (emoteKey.wasPressed()) {
            if (client.player != null && client.world != null && client.currentScreen == null) {
                client.setScreen(new EmoteWheelScreen());
                RoboticSounds.menuOpen();
            }
        }
    }

    public static KeyBinding getZoomKeyBinding() {
        return zoomKey;
    }

    public static KeyBinding getModuleKeyBinding(String name) { return moduleKeys.get(name); }

    public static void setModuleKeyBinding(String name, int keyCode) {
        KeyBinding binding = moduleKeys.get(name);
        if (binding != null) {
            binding.setBoundKey(InputUtil.fromKeyCode(new KeyInput(keyCode, 0, 0)));
            KeyBinding.updateKeysByCode();
        }
    }
}
