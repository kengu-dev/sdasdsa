package cz.robotic.client.sound;

import cz.robotic.client.config.RoboticConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/**
 * Feedback sounds built from vanilla sound events (no custom audio files needed).
 * Two play() overloads accept both plain SoundEvent constants and registry-entry constants.
 */
public final class RoboticSounds {
    private RoboticSounds() {}

    /** Very soft tick when the mouse moves onto a new button. */
    public static void hover() { play(SoundEvents.UI_BUTTON_CLICK, 2.0f, 0.07f); }

    public static void click() { play(SoundEvents.UI_BUTTON_CLICK, 1.0f, 0.5f); }

    public static void tabSwitch() { play(SoundEvents.UI_BUTTON_CLICK, 1.3f, 0.4f); }

    public static void pageTurn() { play(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.2f, 0.5f); }

    public static void toggle(boolean turnedOn) {
        if (turnedOn) {
            play(SoundEvents.UI_BUTTON_CLICK, 1.5f, 0.5f);
            play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.9f, 0.18f);
        } else {
            play(SoundEvents.UI_BUTTON_CLICK, 0.8f, 0.5f);
        }
    }

    /** Menu opening: a whoosh plus a bright chime. */
    public static void menuOpen() {
        play(SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA, 1.5f, 0.3f);
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.4f, 0.35f);
    }

    /** Menu closing: a lower whoosh plus a soft chime. */
    public static void menuClose() {
        play(SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA, 1.1f, 0.25f);
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.9f, 0.25f);
    }

    public static void pick() { play(SoundEvents.UI_BUTTON_CLICK, 1.4f, 0.4f); }

    public static void drop() {
        play(SoundEvents.UI_BUTTON_CLICK, 0.9f, 0.5f);
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.6f, 0.15f);
    }

    public static void zoomIn() { play(SoundEvents.ITEM_SPYGLASS_USE, 1.0f, 0.4f); }

    public static void zoomOut() { play(SoundEvents.ITEM_SPYGLASS_STOP_USING, 1.0f, 0.4f); }

    public static void emote() { play(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.2f, 0.5f); }

    public static void heartbeat() { play(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1.0f, 0.6f); }

    private static void play(RegistryEntry<SoundEvent> entry, float pitch, float volume) {
        play(entry.value(), pitch, volume);
    }

    private static void play(SoundEvent sound, float pitch, float volume) {
        if (!RoboticConfig.DATA.soundsEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getSoundManager() == null) return;
        client.getSoundManager().play(PositionedSoundInstance.master(sound, pitch, volume));
    }
}
