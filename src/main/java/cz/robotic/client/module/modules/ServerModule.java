package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public class ServerModule extends RoboticModule {
    public ServerModule() {
        super("Server", "Shows the address of the server you are playing on.", true, false);
    }

    public String getText() {
        MinecraftClient client = MinecraftClient.getInstance();
        ServerInfo info = client.getCurrentServerEntry();
        if (info != null && info.address != null) return info.address;
        if (client.isInSingleplayer()) return "Singleplayer";
        return "Online";
    }
}
