package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClockModule extends RoboticModule {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ClockModule() {
        super("Clock", "Shows the real-world local time.", true, false);
    }

    public String getTimeText() {
        return LocalTime.now().format(FORMAT);
    }
}
