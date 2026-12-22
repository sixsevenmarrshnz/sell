package ahsell;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class AhSell implements ClientModInitializer {
    static ItemStack item = ItemStack.EMPTY;
    static String price = "1000";
    static String seconds = "10";
    static boolean running = false;
    private static int wait = 0;
    private static boolean prepared = false;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ahsell", "main"));

    @Override
    public void onInitializeClient() {
        KeyMapping menu = key("AH Sell: Menü öffnen", InputConstants.KEY_H);
        // GLFW nutzt das US-Layout: KEY_Y ist auf deutschen Tastaturen die Taste Z
        KeyMapping toggle = key("AH Sell: Start/Stop", InputConstants.KEY_Y);

        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> running = false);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (menu.consumeClick()) {
                running = false;
                mc.gui.setScreen(new SellScreen());
            }
            while (toggle.consumeClick()) {
                if (running) stop(mc, "Gestoppt");
                else if (item.isEmpty() || !validPrice() || interval() < 5)
                    msg(mc, "Erst im Menü Item, Preis und Abstand (min. 5 s) einstellen");
                else {
                    running = true;
                    prepared = false;
                    wait = 0;
                    msg(mc, "Gestartet");
                }
            }
            if (running) tick(mc);
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping(name, InputConstants.Type.KEYSYM, code, CATEGORY));
    }

    static boolean validPrice() {
        return price.matches("\\d+(\\.\\d+)?[kKmM]?");
    }

    static int interval() {
        try { return Integer.parseInt(seconds); }
        catch (NumberFormatException e) { return 0; }
    }

    private static void tick(Minecraft mc) {
        if (wait > 0) { wait--; return; }
        if (mc.gui.screen() != null) return; // pausiert, solange ein Fenster offen ist
        Inventory inv = mc.player.getInventory();

        if (!prepared) {
            int slot = find(inv);
            if (slot < 0) { stop(mc, "Kein passendes Item mehr im Inventar"); return; }
            if (slot < 9) inv.setSelectedSlot(slot);
            else mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId,
                    slot, inv.getSelectedSlot(), ContainerInput.SWAP, mc.player);
            prepared = true;
            wait = 10; // Server Zeit geben, das Item in der Hand zu registrieren
            return;
        }

        prepared = false;
        // Sicherheitsprüfung: nie ein anderes Item verkaufen
        if (!ItemStack.isSameItemSameComponents(item, mc.player.getMainHandItem())) return;
        mc.player.connection.sendCommand("ah sell " + price);
        wait = interval() * 20;
    }

    private static int find(Inventory inv) {
        for (int i = 0; i < 36; i++)
            if (ItemStack.isSameItemSameComponents(item, inv.getItem(i))) return i;
        return -1;
    }

    private static void stop(Minecraft mc, String text) {
        running = false;
        msg(mc, text);
    }

    private static void msg(Minecraft mc, String text) {
        mc.player.sendSystemMessage(Component.literal("[AH Sell] " + text));
    }
}
