package easy;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class AnvilScreen extends Screen {
    private static final Identifier TLO = Identifier.ofVanilla("textures/gui/container/anvil.png");
    private ItemStack wlozony = ItemStack.EMPTY;

    public AnvilScreen() { super(Text.literal("Kowadło")); }

    private int left() { return width / 2 - 88; }
    private int top() { return height / 2 - 83; }

    private boolean over(double mx, double my, int x, int y) {
        x += left();
        y += top();
        return mx >= x && mx < x + 16 && my >= y && my < y + 16;
    }

    // sloty 0-8 to hotbar (dół), 9-35 reszta ekwipunku
    private int sx(int i) { return 8 + i % 9 * 18; }
    private int sy(int i) { return i < 9 ? 142 : 84 + (i / 9 - 1) * 18; }

    private ItemStack wynik() {
        if (wlozony.isEmpty()) return ItemStack.EMPTY;
        ItemStack s = wlozony.copy();
        s.setCount(Math.min(99, wlozony.getCount() * 2));
        return s;
    }

    private void item(DrawContext c, ItemStack s, int x, int y) {
        c.drawItem(s, left() + x, top() + y);
        c.drawStackOverlay(textRenderer, s, left() + x, top() + y);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawTexture(RenderLayer::getGuiTextured, TLO, left(), top(), 0f, 0f, 176, 166, 256, 256);
        c.drawText(textRenderer, title, left() + 60, top() + 6, 0x404040, false);
        ItemStack hover = ItemStack.EMPTY;
        for (int i = 0; i < 36; i++) {
            ItemStack s = client.player.getInventory().getStack(i);
            item(c, s, sx(i), sy(i));
            if (over(mx, my, sx(i), sy(i))) hover = s;
        }
        item(c, wlozony, 27, 47);
        item(c, wynik(), 134, 47);
        if (over(mx, my, 27, 47)) hover = wlozony;
        if (over(mx, my, 134, 47)) hover = wynik();
        if (!hover.isEmpty()) c.drawItemTooltip(textRenderer, hover, mx, my);
    }

    private void oddaj() {
        if (!wlozony.isEmpty() && EasyScreen.daj(client, wlozony)) wlozony = ItemStack.EMPTY;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        var inv = client.player.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getStack(i);
            // tylko fake przedmioty, prawdziwych nie ruszamy
            if (over(mx, my, sx(i), sy(i)) && wlozony.isEmpty() && EasyScreen.jestFake(s)) {
                wlozony = s;
                inv.setStack(i, ItemStack.EMPTY);
                return true;
            }
        }
        if (over(mx, my, 27, 47)) oddaj();
        if (over(mx, my, 134, 47) && !wlozony.isEmpty()) {
            ItemStack kopia = wlozony.copy();
            oddaj();
            if (wlozony.isEmpty()) EasyScreen.daj(client, kopia);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (client.options.inventoryKey.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() {
        if (client.player != null) oddaj();
    }

    @Override
    public boolean shouldPause() { return false; }
}
