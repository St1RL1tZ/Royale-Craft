package royalecraft.item;

import net.minecraft.world.item.Item;

/**
 * Базовый класс заклинаний (огненный шар, стрелы, молния, гром, яд).
 * Каждое заклинание стоит эликсир.
 */
public abstract class SpellItem extends Item {
    protected final int elixirCost;

    public SpellItem(int elixirCost, Properties properties) {
        super(properties);
        this.elixirCost = elixirCost;
    }

    public int getElixirCost() {
        return elixirCost;
    }
}
