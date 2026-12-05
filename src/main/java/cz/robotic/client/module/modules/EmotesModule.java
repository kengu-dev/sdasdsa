package cz.robotic.client.module.modules;

import cz.robotic.client.emote.Emotes;
import cz.robotic.client.module.RoboticModule;

public class EmotesModule extends RoboticModule {
    public EmotesModule() {
        super("Emotes", "Turns :heart: style codes in chat into symbols. Emote wheel works always.", false, true);
    }

    public String apply(String message) {
        return isEnabled() ? Emotes.apply(message) : message;
    }
}
