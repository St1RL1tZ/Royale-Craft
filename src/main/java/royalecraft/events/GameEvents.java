package royalecraft.events;

import royalecraft.RoyaleCraftMod;
import royalecraft.util.ElixirHelper;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Общие игровые события на Forge-шине: реген эликсира игроков.
 */
@EventBusSubscriber(modid = RoyaleCraftMod.MOD_ID, bus = EventBusSubscriber.Bus.FORGE)
public class GameEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.side != LogicalSide.SERVER) {
            return;
        }

        Player player = event.player;
        // Регенерация эликсира: +1 каждые 5 секунд (до предела в 10)
        if (player.tickCount % 100 == 0 && ElixirHelper.getElixir(player) < ElixirHelper.MAX_ELIXIR) {
            ElixirHelper.add(player, 1);
        }
    }
}
