package royalecraft.item;

import royalecraft.RoyaleCraftMod;
import royalecraft.entity.ModEntityTypes;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Предметы мода: карты призыва войск и заклинания.
 * Каждая карта стоит эликсир и имеет краткую перезарядку.
 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RoyaleCraftMod.MOD_ID);

    // ---------- Карты войск ----------
    public static final RegistryObject<Item> KNIGHT_CARD = registerCard("knight_card", ModEntityTypes.KNIGHT.get(), 3, 1);
    public static final RegistryObject<Item> ARCHER_CARD = registerCard("archer_card", ModEntityTypes.ARCHER.get(), 4, 1);
    public static final RegistryObject<Item> GIANT_CARD = registerCard("giant_card", ModEntityTypes.GIANT.get(), 6, 1);
    public static final RegistryObject<Item> GOBLIN_CARD = registerCard("goblin_card", ModEntityTypes.GOBLIN.get(), 2, 1);
    public static final RegistryObject<Item> SPEAR_GOBLINS_CARD = registerCard("spear_goblins_card", ModEntityTypes.SPEAR_GOBLIN.get(), 3, 3);
    public static final RegistryObject<Item> MINIONS_CARD = registerCard("minions_card", ModEntityTypes.MINION.get(), 4, 3);
    public static final RegistryObject<Item> MINI_PEKKA_CARD = registerCard("mini_pekka_card", ModEntityTypes.MINI_PEKKA.get(), 5, 1);
    public static final RegistryObject<Item> VALKYRIE_CARD = registerCard("valkyrie_card", ModEntityTypes.VALKYRIE.get(), 5, 1);
    public static final RegistryObject<Item> SKELETONS_CARD = registerCard("skeletons_card", ModEntityTypes.SKELETON_ROYALE.get(), 1, 6);

    // ---------- Заклинания ----------
    public static final RegistryObject<Item> FIREBALL_SPELL = registerSpell("fireball_spell", new FireballItem(new Properties().stacksTo(16)), 6);
    public static final RegistryObject<Item> ARROWS_SPELL = registerSpell("arrows_spell", new ArrowsItem(new Properties().stacksTo(16)), 3);
    public static final RegistryObject<Item> LIGHTNING_SPELL = registerSpell("lightning_spell", new LightningItem(new Properties().stacksTo(16)), 6);
    public static final RegistryObject<Item> ZAP_SPELL = registerSpell("zap_spell", new ZapItem(new Properties().stacksTo(16)), 2);
    public static final RegistryObject<Item> POISON_SPELL = registerSpell("poison_spell", new PoisonItem(new Properties().stacksTo(16)), 4);

    private static RegistryObject<Item> registerCard(String name, EntityType<? extends LivingEntity> troopType, int elixirCost, int spawnCount) {
        return ITEMS.register(name, () -> new CardItem(troopType, elixirCost, spawnCount, new Properties()));
    }

    private static RegistryObject<Item> registerSpell(String name, Item item, int elixirCost) {
        return ITEMS.register(name, item);
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
