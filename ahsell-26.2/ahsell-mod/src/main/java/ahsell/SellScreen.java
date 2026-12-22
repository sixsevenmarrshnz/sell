package ahsell;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SellScreen extends Screen {
    SellScreen() { super(Component.literal("AH Sell")); }

    private int slotX(int i) { return width / 2 - 99 + (i % 9) * 22; }
    private int slotY(int i) { return 35 + (i / 9) * 22; }

    @Override
    protected void init() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            Button b = Button.builder(Component.empty(), x -> AhSell.item = stack.copy())
                    .bounds(slotX(i), slotY(i), 20, 20).build();
            b.active = !stack.isEmpty();
            addRenderableWidget(b);
        }
        field(150, "Preis", AhSell.price, v -> AhSell.price = v.trim());
        field(175, "Abstand in Sekunden", AhSell.seconds, v -> AhSell.seconds = v.trim());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(width / 2 - 50, 205, 100, 20).build());
    }

    private void field(int y, String label, String value, java.util.function.Consumer<String> onChange) {
        EditBox box = new EditBox(font, width / 2 + 10, y, 90, 18, Component.literal(label));
        box.setValue(value);
        box.setResponder(onChange);
        addRenderableWidget(box);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        String chosen = AhSell.item.isEmpty() ? "Klicke auf ein Item"
                : "Gewählt: " + AhSell.item.getHoverName().getString();
        g.centeredText(font, chosen, width / 2, 18, 0xFFFFFFFF);
        g.text(font, "Preis:", width / 2 - 100, 155, 0xFFFFFFFF);
        g.text(font, "Abstand (Sek.):", width / 2 - 100, 180, 0xFFFFFFFF);

        ItemStack hovered = ItemStack.EMPTY;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            g.item(stack, slotX(i) + 2, slotY(i) + 2);
            g.itemDecorations(font, stack, slotX(i) + 2, slotY(i) + 2);
            if (mouseX >= slotX(i) && mouseX < slotX(i) + 20
                    && mouseY >= slotY(i) && mouseY < slotY(i) + 20) hovered = stack;
        }
        if (!hovered.isEmpty()) g.setTooltipForNextFrame(font, hovered, mouseX, mouseY);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
