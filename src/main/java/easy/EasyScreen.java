package easy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Menu jak skrzynka. Przedmioty trafiają do ekwipunku tylko po stronie klienta. */
public class EasyScreen extends Screen {
    private static final List<ItemStack> ITEMY = new ArrayList<>();
    private static final Identifier SKRZYNKA = Identifier.ofVanilla("textures/gui/container/generic_54.png");

    // numery modeli z paczki tekstur anarchii
    private static final Map<String, Integer> M = new HashMap<>();

    static {
        M.put("Totem ułaskawienia", 1);
        M.put("Excalibur", 5);
        M.put("Korona Anarchii", 1);
        M.put("Piekielny miecz", 666);
        M.put("Smoczy miecz", 1);
        M.put("Siekiera Grincha", 1);
        M.put("Kosa", 1);
        M.put("Róg Jednorożca", 1);
        M.put("Wędka surferka", 1);
        M.put("Różdżka iluzjonisty", 2);
        M.put("Trójząb Posejdona", 2);
        M.put("Kostka Rubika", 1);
        M.put("Dynamit", 523);
        M.put("Bombarda maxima", 1);
        M.put("Spleśniała kanapka", 53);
        M.put("Marchewkowy miecz", 1);
        M.put("Marchewkowa kusza", 1);
        M.put("Zajęczy miecz", 2);
        M.put("Łuk kupidyna", 1);
        M.put("Róża Kupidyna", 1);
        M.put("Sakiewka dropu", 1);
        M.put("Wampirze jabłko", 1);
        M.put("Arcus Magnus", 5324);
        M.put("Parawan", 1);
        M.put("Lizak", 1);
        M.put("Księga: Ułaskawienie", 24);
        M.put("Boski topór", 3462232);
        M.put("Łopata Grincha", 4572321);
        M.put("Cukierek", 1);
        M.put("Wata cukrowa", 1);
        M.put("Piernik", 346521);
        M.put("Śnieżka", 1);
        M.put("Turbo trap", 50);
        M.put("Turbo domek", 51);
        M.put("Magnes", 20260601);
        add(Items.TOTEM_OF_UNDYING, "Totem ułaskawienia", Formatting.GREEN, "Trzymany w ręce chroni", "przedmioty po śmierci.");
        add(Items.NETHERITE_SWORD, "Excalibur", Formatting.BLUE, "Ostrość VI, Zaklęty ogień II", "Każde zabójstwo wzmacnia miecz.");
        add(Items.GOLDEN_HELMET, "Korona Anarchii", Formatting.GOLD, "Po założeniu: Szybkość II,", "Siła II, Odporność III.");
        add(Items.NETHERITE_SWORD, "Piekielny miecz", Formatting.RED, "Miecz prosto z piekła.");
        add(Items.NETHERITE_SWORD, "Smoczy miecz", Formatting.DARK_PURPLE, "Ostrze o smoczej mocy.");
        add(Items.SHIELD, "Piekielna tarcza", Formatting.RED, "Tarcza z samego Netheru.");
        add(Items.GOLDEN_AXE, "Siekiera Grincha", Formatting.DARK_GREEN, "Świąteczna siekiera Grincha.");
        add(Items.NETHERITE_HOE, "Kosa", Formatting.GRAY, "Zbiera krwawe żniwo.");
        add(Items.GOAT_HORN, "Róg Jednorożca", Formatting.LIGHT_PURPLE, "Przywołuje jednorożca.");
        add(Items.FISHING_ROD, "Wędka surferka", Formatting.AQUA, "Złap falę!");
        add(Items.GOLDEN_AXE, "Różdżka iluzjonisty", Formatting.LIGHT_PURPLE, "Myli przeciwników iluzją.");
        add(Items.TRIDENT, "Trójząb Posejdona", Formatting.AQUA, "Po rzucie uderza piorun.");
        add(Items.HEART_OF_THE_SEA, "Kostka Rubika", Formatting.YELLOW, "Uderz gracza, aby pomieszać", "jego ekwipunek.");
        add(Items.RED_CANDLE, "Dynamit", Formatting.RED, "PPM: niszczy bedrock.");
        add(Items.FIRE_CHARGE, "Bombarda maxima", Formatting.GOLD, "Potężna eksplozja.");
        add(Items.REDSTONE, "Krew wampira", Formatting.DARK_RED, "PPM: odnawia całe zdrowie.");
        add(Items.POISONOUS_POTATO, "Spleśniała kanapka", Formatting.DARK_GREEN, "Uderzenie zaraża przeciwnika.");
        add(Items.GOLDEN_SWORD, "Marchewkowy miecz", Formatting.GOLD, "Ostra jak marchewka.");
        add(Items.CROSSBOW, "Marchewkowa kusza", Formatting.GOLD, "Wielkanocna kusza.");
        add(Items.IRON_SWORD, "Zajęczy miecz", Formatting.WHITE, "Skoczny jak zając.");
        add(Items.BOW, "Łuk kupidyna", Formatting.LIGHT_PURPLE, "Strzała prosto w serce.");
        add(Items.POPPY, "Róża Kupidyna", Formatting.RED, "Walentynkowa pamiątka.");
        add(Items.STICK, "Zatruty ołówek", Formatting.DARK_GREEN, "Lepiej go nie gryźć.");
        add(Items.RABBIT_FOOT, "Sakiewka dropu", Formatting.YELLOW, "Skrywa łupy.");
        add(Items.ENCHANTED_GOLDEN_APPLE, "Wampirze jabłko", Formatting.DARK_RED, "Smakuje krwią.");
        add(Items.BOW, "Arcus Magnus", Formatting.DARK_AQUA, "Wielki łuk.");
        add(Items.FEATHER, "Parawan", Formatting.AQUA, "Osłona plażowicza.");
        add(Items.ALLIUM, "Lizak", Formatting.LIGHT_PURPLE, "Słodka eventówka.");
        add(Items.DEAD_BUSH, "Rózga", Formatting.GRAY, "Dla niegrzecznych.");
        add(Items.EGG, "Lewe jajko", Formatting.YELLOW, "Tajemnicze jajko.");
        add(Items.ENCHANTED_BOOK, "Księga: Ułaskawienie", Formatting.GREEN, "Przedmiot eventowy.");
        add(Items.IRON_AXE, "Boski topór", Formatting.GOLD, "Przedmiot eventowy.");
        add(Items.DIAMOND_SHOVEL, "Łopata Grincha", Formatting.DARK_GREEN, "Przedmiot eventowy.");
        add(Items.SUGAR, "Cukierek", Formatting.LIGHT_PURPLE, "Przedmiot eventowy.");
        add(Items.PINK_DYE, "Wata cukrowa", Formatting.LIGHT_PURPLE, "Przedmiot eventowy.");
        add(Items.COOKIE, "Piernik", Formatting.GOLD, "Przedmiot eventowy.");
        add(Items.SNOWBALL, "Śnieżka", Formatting.AQUA, "Przedmiot eventowy.");
        add(Items.EGG, "Turbo trap", Formatting.GREEN, "Przedmiot eventowy.");
        add(Items.EGG, "Turbo domek", Formatting.YELLOW, "Przedmiot eventowy.");
        add(Items.HEAVY_CORE, "Magnes", Formatting.RED, "Przedmiot eventowy.");
    }

    /** Nazwa z gradientem od jasnego do podstawowego koloru. */
    static Text gradient(String name, int rgb) {
        MutableText out = Text.empty();
        for (int i = 0; i < name.length(); i++) {
            float t = 0.55f * (1 - (float) i / Math.max(1, name.length() - 1));
            int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
            int c = ((int) (r + (255 - r) * t) << 16) | ((int) (g + (255 - g) * t) << 8) | (int) (b + (255 - b) * t);
            out.append(Text.literal(String.valueOf(name.charAt(i))).styled(s -> s.withColor(c).withBold(true).withItalic(false)));
        }
        return out;
    }

    private static Text linia(String text, Formatting color) {
        return Text.literal(text).styled(s -> s.withColor(color).withItalic(false));
    }

    static ItemStack zrob(Item item, String name, Formatting color, String... opis) {
        ItemStack s = new ItemStack(item);
        int rgb = color.getColorValue();
        s.set(DataComponentTypes.CUSTOM_NAME, gradient(name, rgb));
        List<Text> lore = new ArrayList<>();
        lore.add(Text.empty());
        for (String l : opis) lore.add(Text.empty().append(linia("» ", color)).append(linia(l, Formatting.GRAY)));
        lore.add(Text.empty());
        lore.add(linia("fake", Formatting.DARK_GRAY));
        s.set(DataComponentTypes.LORE, new LoreComponent(lore));
        s.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, false);
        NbtCompound nbt = new NbtCompound();
        nbt.putBoolean("easyfake", true);
        s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        return s;
    }

    private static void add(Item item, String name, Formatting color, String... opis) {
        ItemStack s = zrob(item, name, color, opis);
        Integer m = M.get(name);
        if (m != null) s.set(DataComponentTypes.CUSTOM_MODEL_DATA,
                new CustomModelDataComponent(List.of((float) m), List.of(), List.of(), List.of()));
        ITEMY.add(s);
    }

    static boolean jestFake(ItemStack s) {
        NbtComponent c = s.get(DataComponentTypes.CUSTOM_DATA);
        return c != null && c.copyNbt().getBoolean("easyfake");
    }

    private static final ItemStack NADAJ = zrob(Items.ANVIL, "NADAJ KOWADŁO", Formatting.GOLD, "Kliknij, aby dostać Kowadło.");

    public EasyScreen() { super(Text.literal("Eventówki")); }

    private int left() { return width / 2 - 88; }
    private int top() { return height / 2 - 70; }

    private int indexAt(double mx, double my) {
        for (int i = 0; i < 45; i++) {
            int x = left() + 8 + i % 9 * 18, y = top() + 18 + i / 9 * 18;
            if (mx >= x && mx < x + 16 && my >= y && my < y + 16) return i;
        }
        return -1;
    }

    private ItemStack at(int i) {
        if (i >= 0 && i < ITEMY.size()) return ITEMY.get(i);
        return i == 40 ? NADAJ : ItemStack.EMPTY;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawTexture(RenderLayer::getGuiTextured, SKRZYNKA, left(), top(), 0f, 0f, 176, 107, 256, 256);
        c.drawTexture(RenderLayer::getGuiTextured, SKRZYNKA, left(), top() + 107, 0f, 215f, 176, 7, 256, 256);
        c.drawText(textRenderer, title, left() + 8, top() + 6, 0x404040, false);
        for (int i = 0; i < 45; i++) c.drawItem(at(i), left() + 8 + i % 9 * 18, top() + 18 + i / 9 * 18);
        int i = indexAt(mx, my);
        if (i >= 0 && !at(i).isEmpty()) c.drawItemTooltip(textRenderer, at(i), mx, my);
    }

    static boolean daj(net.minecraft.client.MinecraftClient client, ItemStack s) {
        int slot = client.player.getInventory().getEmptySlot();
        if (slot < 0) return false;
        client.player.getInventory().setStack(slot, s);
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        ItemStack s = at(indexAt(mx, my));
        if (s.isEmpty()) return false;
        if (s == NADAJ) {
            daj(client, zrob(Items.ANVIL, "Kowadło", Formatting.YELLOW, "Kliknij PPM, aby otworzyć."));
            close();
        } else {
            daj(client, s.copy());
        }
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
