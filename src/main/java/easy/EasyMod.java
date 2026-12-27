package easy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class EasyMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("easykopiowanie").executes(ctx -> {
                var client = ctx.getSource().getClient();
                client.send(() -> client.setScreen(new EasyScreen()));
                return 1;
            })));
    }
}
