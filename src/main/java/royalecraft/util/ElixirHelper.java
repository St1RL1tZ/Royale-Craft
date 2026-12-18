package royalecraft.util;

import net.minecraft.world.entity.player.Player;

/**
 * Система эликсира игрока (MVP-версия).
 * Значение хранится в persistent-данных игрока, поэтому автоматически
 * сохраняется с миром. Для MVP синхронизация на клиент реализована
 * упрощённо: HUD читает локальную копию (в одиночной игре всё корректно).
 *
 * TODO: добавить правильную синхронизацию через Forge SimpleChannel (пакет
 * синхронизации эликсира) и możliwoсть настройки скорости регена.
 */
public class ElixirHelper {
    public static final String NBT_ELIXIR = "royalecraft_elixir";
    public static final int MAX_ELIXIR = 10;

    private ElixirHelper() {
    }

    public static void init() {
        // Заглушка под будущую инициализацию (конфиги и т.д.)
    }

    public static int getElixir(Player player) {
        return player.getPersistentData().getInt(NBT_ELIXIR);
    }

    public static void setElixir(Player player, int value) {
        player.getPersistentData().putInt(NBT_ELIXIR, Math.clamp(value, 0, MAX_ELIXIR));
    }

    public static boolean canSpend(Player player, int cost) {
        return getElixir(player) >= cost;
    }

    public static void spend(Player player, int cost) {
        setElixir(player, getElixir(player) - cost);
    }

    public static void add(Player player, int amount) {
        setElixir(player, getElixir(player) + amount);
    }
}
