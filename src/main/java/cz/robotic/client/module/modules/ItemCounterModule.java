package cz.robotic.client.module.modules;

import cz.robotic.client.module.RoboticModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ItemCounterModule extends RoboticModule {
    public ItemCounterModule() {
        super("Item Counter", "Counts totems, pearls, golden apples and crystals in your inventory.", true, false);
    }

    public List<String> getLines(MinecraftClient client) {
        List<String> lines = new ArrayList<>();
        if (client.player == null) return lines;
        PlayerInventory inv = client.player.getInventory();
        add(lines, "Totems", count(inv, Items.TOTEM_OF_UNDYING));
        add(lines, "Pearls", count(inv, Items.ENDER_PEARL));
        add(lines, "G-Apples", count(inv, Items.GOLDEN_APPLE));
        add(lines, "Crystals", count(inv, Items.END_CRYSTAL));
        return lines;
    }

    private static void add(List<String> lines, String label, int amount) {
        if (amount > 0) lines.add(label + ": " + amount);
    }

    private static int count(PlayerInventory inv, Item item) {
        int total = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }
}
