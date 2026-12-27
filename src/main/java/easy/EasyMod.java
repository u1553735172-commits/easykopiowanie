package easy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class EasyMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // FAIL po stronie klienta = nic nie idzie do serwera
        UseItemCallback.EVENT.register((player, world, hand) -> kowadlo(world.isClient, player.getStackInHand(hand)));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> kowadlo(world.isClient, player.getStackInHand(hand)));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("easykopiowanie").executes(ctx -> {
                var client = ctx.getSource().getClient();
                client.send(() -> client.setScreen(new EasyScreen()));
                return 1;
            })));
    }

    private static ActionResult kowadlo(boolean klient, ItemStack stack) {
        if (!klient || !EasyScreen.jestFake(stack)) return ActionResult.PASS;
        // inne fake przedmioty: blokujemy użycie, żeby nic nie szło do serwera
        if (!stack.isOf(Items.ANVIL)) return ActionResult.FAIL;
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.send(() -> mc.setScreen(new AnvilScreen()));
        return ActionResult.FAIL;
    }
}
