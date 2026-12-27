package easy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.component.DataComponentTypes;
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
        s.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        NbtCompound nbt = new NbtCompound();
        nbt.putBoolean("easyfake", true);
        s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        return s;
    }

    private static void add(Item item, String name, Formatting color, String... opis) {
        ITEMY.add(zrob(item, name, color, opis));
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
