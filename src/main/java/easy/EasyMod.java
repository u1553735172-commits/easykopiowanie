package easy;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Blocks;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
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
        UseItemCallback.EVENT.register((player, world, hand) ->
                world.isClient && EasyScreen.jestFake(player.getStackInHand(hand)) ? ActionResult.FAIL : ActionResult.PASS);

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            BlockPos klik = hit.getBlockPos();
            if (jestKowadlem(world, klik)) {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.send(() -> mc.setScreen(new AnvilScreen()));
                return ActionResult.FAIL;
            }
            ItemStack stack = player.getStackInHand(hand);
            if (!EasyScreen.jestFake(stack)) return ActionResult.PASS;
            BlockPos pos = klik.offset(hit.getSide());
            if (stack.isOf(Items.ANVIL) && world.getBlockState(pos).isReplaceable()) {
                world.setBlockState(pos, Blocks.ANVIL.getDefaultState()
                        .with(AnvilBlock.FACING, player.getHorizontalFacing().rotateYClockwise()), 3);
                KOWADLA.put(pos.toImmutable(), world);
                stack.decrement(1);
                player.swingHand(hand);
            }
            return ActionResult.FAIL;
        });

        // lewy przycisk na fake kowadle = podnosisz je z powrotem
        AttackBlockCallback.EVENT.register((player, world, hand, pos, side) -> {
            if (!world.isClient || !jestKowadlem(world, pos)) return ActionResult.PASS;
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
            KOWADLA.remove(pos);
            EasyScreen.daj(MinecraftClient.getInstance(),
                    EasyScreen.zrob(Items.ANVIL, "Kowadło", Formatting.YELLOW, "Postaw i kliknij PPM."));
            return ActionResult.FAIL;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("easykopiowanie").executes(ctx -> {
                var client = ctx.getSource().getClient();
                client.send(() -> client.setScreen(new EasyScreen()));
                return 1;
            })));
    }

    private static final Map<BlockPos, World> KOWADLA = new HashMap<>();

    private static boolean jestKowadlem(World world, BlockPos pos) {
        return KOWADLA.get(pos) == world && world.getBlockState(pos).isOf(Blocks.ANVIL);
    }
}
