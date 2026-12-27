package easy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Wszystko dzieje się tylko w tym oknie: zero pakietów do serwera, prawdziwy ekwipunek bez zmian. */
public class EasyScreen extends Screen {
    private static final List<ItemStack> EVENTOWKI = new ArrayList<>();
    private static final ItemStack[] EQ = new ItemStack[27];
    private static ItemStack wlozony = ItemStack.EMPTY;
    private boolean kowadlo = false;

    static {
        add(Items.TOTEM_OF_UNDYING, "Totem ułaskawienia", Formatting.GREEN, "Trzymany w ręce chroni", "przedmioty po śmierci.");
        add(Items.NETHERITE_SWORD, "Excalibur", Formatting.BLUE, "Ostrość VI, Zaklęty ogień II", "Każde zabójstwo wzmacnia miecz.");
        add(Items.GOLDEN_HELMET, "Korona Anarchii", Formatting.GOLD, "Po założeniu: Szybkość II,", "Siła II, Odporność III.");
        add(Items.NETHERITE_SWORD, "Piekielny miecz", Formatting.RED, "Miecz prosto z piekła.");
        add(Items.NETHERITE_SWORD, "Smoczy miecz", Formatting.DARK_PURPLE, "Ostrze o smoczej mocy.");
        add(Items.SHIELD, "Piekielna tarcza", Formatting.RED, "Tarcza z samego Netheru.");
        add(Items.NETHERITE_AXE, "Siekiera Grincha", Formatting.DARK_GREEN, "Świąteczna siekiera Grincha.");
        add(Items.NETHERITE_HOE, "Kosa", Formatting.GRAY, "Zbiera krwawe żniwo.");
        add(Items.GOAT_HORN, "Róg Jednorożca", Formatting.LIGHT_PURPLE, "Przywołuje jednorożca.");
        add(Items.FISHING_ROD, "Wędka surferka", Formatting.AQUA, "Złap falę!");
        add(Items.BLAZE_ROD, "Różdżka iluzjonisty", Formatting.LIGHT_PURPLE, "Myli przeciwników iluzją.");
        add(Items.TRIDENT, "Trójząb Posejdona", Formatting.AQUA, "Po rzucie uderza piorun.");
        add(Items.PLAYER_HEAD, "Kostka Rubika", Formatting.YELLOW, "Uderz gracza, aby pomieszać", "jego ekwipunek.");
        add(Items.TNT, "Dynamit", Formatting.RED, "PPM: niszczy bedrock.");
        add(Items.FIRE_CHARGE, "Bombarda maxima", Formatting.GOLD, "Potężna eksplozja.");
        add(Items.REDSTONE, "Krew wampira", Formatting.DARK_RED, "PPM: odnawia całe zdrowie.");
        add(Items.BREAD, "Spleśniała kanapka", Formatting.DARK_GREEN, "Uderzenie zaraża przeciwnika.");
        add(Items.GOLDEN_SWORD, "Marchewkowy miecz", Formatting.GOLD, "Ostra jak marchewka.");
        add(Items.CROSSBOW, "Marchewkowa kusza", Formatting.GOLD, "Wielkanocna kusza.");
        add(Items.IRON_SWORD, "Zajęczy miecz", Formatting.WHITE, "Skoczny jak zając.");
        add(Items.BOW, "Łuk kupidyna", Formatting.LIGHT_PURPLE, "Strzała prosto w serce.");
        add(Items.POPPY, "Róża Kupidyna", Formatting.RED, "Walentynkowa pamiątka.");
        add(Items.STICK, "Zatruty ołówek", Formatting.DARK_GREEN, "Lepiej go nie gryźć.");
        add(Items.BUNDLE, "Sakiewka dropu", Formatting.YELLOW, "Skrywa łupy.");
        add(Items.APPLE, "Wampirze jabłko", Formatting.DARK_RED, "Smakuje krwią.");
        add(Items.BOW, "Arcus Magnus", Formatting.DARK_AQUA, "Wielki łuk.");
        add(Items.PAINTING, "Parawan", Formatting.AQUA, "Osłona plażowicza.");
        add(Items.SUGAR_CANE, "Lizak", Formatting.LIGHT_PURPLE, "Słodka eventówka.");
        add(Items.DEAD_BUSH, "Rózga", Formatting.GRAY, "Dla niegrzecznych.");
        add(Items.EGG, "Lewe jajko", Formatting.YELLOW, "Tajemnicze jajko.");
        for (int i = 0; i < EQ.length; i++) EQ[i] = ItemStack.EMPTY;
    }

    private static void add(Item item, String name, Formatting color, String... lore) {
        ItemStack s = new ItemStack(item);
        s.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name).styled(st -> st.withColor(color).withBold(true).withItalic(false)));
        List<Text> lines = new ArrayList<>();
        for (String l : lore) lines.add(Text.literal(l).styled(st -> st.withColor(Formatting.GRAY).withItalic(false)));
        lines.add(Text.literal("Przedmiot eventowy (fake)").styled(st -> st.withColor(Formatting.DARK_GRAY).withItalic(false)));
        s.set(DataComponentTypes.LORE, new LoreComponent(lines));
        s.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        EVENTOWKI.add(s);
    }

    public EasyScreen() { super(Text.literal("EasyKopiowanie")); }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal(kowadlo ? "WRÓĆ DO EVENTÓWEK" : "NADAJ KOWADŁO"), b -> {
            kowadlo = !kowadlo;
            clearAndInit();
        }).dimensions(width / 2 - 80, height / 2 + 75, 160, 20).build());
    }

    private int gx(int i) { return width / 2 - 90 + (i % 9) * 20; }
    private int gy(int i) { return height / 2 + (kowadlo ? 0 : -50) + (i / 9) * 20; }

    private boolean over(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 18 && my >= y && my < y + 18;
    }

    private void slot(DrawContext c, ItemStack s, int x, int y, int mx, int my) {
        c.fill(x, y, x + 18, y + 18, over(mx, my, x, y) ? 0xFFAAAAAA : 0xFF555555);
        c.drawItem(s, x + 1, y + 1);
        c.drawStackOverlay(textRenderer, s, x + 1, y + 1);
    }

    private ItemStack wynik() {
        if (wlozony.isEmpty()) return ItemStack.EMPTY;
        ItemStack s = wlozony.copy();
        s.setCount(Math.min(64, wlozony.getCount() * 2));
        return s;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, kowadlo ? "Kowadło kopiujące" : "Eventówki (kliknij, aby wziąć)",
                width / 2, height / 2 - 70, 0xFFFFFF);
        ItemStack hover = ItemStack.EMPTY;
        int n = kowadlo ? EQ.length : EVENTOWKI.size();
        for (int i = 0; i < n; i++) {
            ItemStack s = kowadlo ? EQ[i] : EVENTOWKI.get(i);
            slot(c, s, gx(i), gy(i), mx, my);
            if (over(mx, my, gx(i), gy(i))) hover = s;
        }
        if (kowadlo) {
            int y = height / 2 - 40;
            slot(c, wlozony, width / 2 - 40, y, mx, my);
            c.drawCenteredTextWithShadow(textRenderer, "->", width / 2, y + 5, 0xFFFFFF);
            slot(c, wynik(), width / 2 + 22, y, mx, my);
            if (over(mx, my, width / 2 - 40, y)) hover = wlozony;
            if (over(mx, my, width / 2 + 22, y)) hover = wynik();
        }
        if (!hover.isEmpty()) c.drawItemTooltip(textRenderer, hover, mx, my);
    }

    /** Dodaje do fake ekwipunku; zwraca false, gdy brak miejsca. */
    private boolean daj(ItemStack s) {
        for (int i = 0; i < EQ.length; i++)
            if (EQ[i].isEmpty()) { EQ[i] = s; return true; }
        return false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int n = kowadlo ? EQ.length : EVENTOWKI.size();
        for (int i = 0; i < n; i++) {
            if (!over(mx, my, gx(i), gy(i))) continue;
            if (!kowadlo) daj(EVENTOWKI.get(i).copy());
            else if (!EQ[i].isEmpty()) {
                ItemStack stary = wlozony;
                wlozony = EQ[i];
                EQ[i] = stary;
            }
            return true;
        }
        if (kowadlo && !wlozony.isEmpty()) {
            int y = height / 2 - 40;
            if (over(mx, my, width / 2 + 22, y) && daj(wynik())) { wlozony = ItemStack.EMPTY; return true; }
            if (over(mx, my, width / 2 - 40, y) && daj(wlozony)) { wlozony = ItemStack.EMPTY; return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
