package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;

public class MemoryModule extends RoboticModule {
    private static final long MB = 1024L * 1024L;

    public MemoryModule() {
        super("Memory", "Shows JVM heap usage (used / allocated MB).", true, false);
    }

    public String getMemoryText() {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / MB;
        long max = rt.maxMemory() / MB;
        return used + " / " + max + " MB";
    }
}
