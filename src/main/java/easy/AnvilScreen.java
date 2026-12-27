package easy;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class AnvilScreen extends Screen {
    private static final Identifier TLO = Identifier.ofVanilla("textures/gui/container/anvil.png");
    private ItemStack pierwszy = ItemStack.EMPTY;
    private ItemStack drugi = ItemStack.EMPTY;
    private ItemStack kursor = ItemStack.EMPTY;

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

    /** Wynik to kopia przedmiotu z pierwszego pola (lub drugiego, gdy pierwsze puste). */
    private ItemStack wynik() {
        return (pierwszy.isEmpty() ? drugi : pierwszy).copy();
    }

    private void item(DrawContext c, ItemStack s, int x, int y, int mx, int my) {
        c.drawItem(s, left() + x, top() + y);
        c.drawStackOverlay(textRenderer, s, left() + x, top() + y);
        if (over(mx, my, x, y)) c.fill(left() + x, top() + y, left() + x + 16, top() + y + 16, 0x60FFFFFF);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawTexture(RenderLayer::getGuiTextured, TLO, left(), top(), 0f, 0f, 176, 166, 256, 256);
        c.drawText(textRenderer, title, left() + 60, top() + 6, 0x404040, false);
        c.drawText(textRenderer, "Ekwipunek", left() + 8, top() + 72, 0x404040, false);
        ItemStack hover = ItemStack.EMPTY;
        for (int i = 0; i < 36; i++) {
            ItemStack s = client.player.getInventory().getStack(i);
            item(c, s, sx(i), sy(i), mx, my);
            if (over(mx, my, sx(i), sy(i))) hover = s;
        }
        item(c, pierwszy, 27, 47, mx, my);
        item(c, drugi, 76, 47, mx, my);
        item(c, wynik(), 134, 47, mx, my);
        if (over(mx, my, 27, 47)) hover = pierwszy;
        if (over(mx, my, 76, 47)) hover = drugi;
        if (over(mx, my, 134, 47)) hover = wynik();
        if (!kursor.isEmpty()) {
            c.getMatrices().push();
            c.getMatrices().translate(0, 0, 300);
            c.drawItem(kursor, mx - 8, my - 8);
            c.getMatrices().pop();
        } else if (!hover.isEmpty()) {
            c.drawItemTooltip(textRenderer, hover, mx, my);
        }
    }

    private void oddaj() {
        if (!kursor.isEmpty() && EasyScreen.daj(client, kursor)) kursor = ItemStack.EMPTY;
        if (!pierwszy.isEmpty() && EasyScreen.daj(client, pierwszy)) pierwszy = ItemStack.EMPTY;
        if (!drugi.isEmpty() && EasyScreen.daj(client, drugi)) drugi = ItemStack.EMPTY;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        var inv = client.player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (!over(mx, my, sx(i), sy(i))) continue;
            ItemStack s = inv.getStack(i);
            // prawdziwych przedmiotów nie ruszamy
            if (s.isEmpty() || EasyScreen.jestFake(s)) {
                inv.setStack(i, kursor);
                kursor = s;
            }
            return true;
        }
        if (over(mx, my, 27, 47)) {
            ItemStack t = pierwszy;
            pierwszy = kursor;
            kursor = t;
        } else if (over(mx, my, 76, 47)) {
            ItemStack t = drugi;
            drugi = kursor;
            kursor = t;
        } else if (over(mx, my, 134, 47) && kursor.isEmpty() && !wynik().isEmpty()) {
            kursor = wynik();
            oddajPola();
        }
        return true;
    }

    /** Po wzięciu wyniku oryginały wracają do ekwipunku, więc masz o jedną sztukę więcej. */
    private void oddajPola() {
        if (!pierwszy.isEmpty() && EasyScreen.daj(client, pierwszy)) pierwszy = ItemStack.EMPTY;
        if (!drugi.isEmpty() && EasyScreen.daj(client, drugi)) drugi = ItemStack.EMPTY;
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
