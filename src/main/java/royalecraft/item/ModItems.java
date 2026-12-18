package royalecraft.item;

import royalecraft.RoyaleCraftMod;
import royalecraft.entity.ModEntityTypes;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Предметы мода: карты призыва войск и заклинания.
 * Каждая карта стоит эликсир и имеет краткую перезарядку.
 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RoyaleCraftMod.MOD_ID);

    // ---------- Карты войск ----------
    public static final RegistryObject<Item> KNIGHT_CARD = registerCard("knight_card", ModEntityTypes.KNIGHT, 3, 1);
    public static final RegistryObject<Item> ARCHER_CARD = registerCard("archer_card", ModEntityTypes.ARCHER, 4, 1);
    public static final RegistryObject<Item> GIANT_CARD = registerCard("giant_card", ModEntityTypes.GIANT, 6, 1);
    public static final RegistryObject<Item> GOBLIN_CARD = registerCard("goblin_card", ModEntityTypes.GOBLIN, 2, 1);
    public static final RegistryObject<Item> SPEAR_GOBLINS_CARD = registerCard("spear_goblins_card", ModEntityTypes.SPEAR_GOBLIN, 3, 3);
    public static final RegistryObject<Item> MINIONS_CARD = registerCard("minions_card", ModEntityTypes.MINION, 4, 3);
    public static final RegistryObject<Item> MINI_PEKKA_CARD = registerCard("mini_pekka_card", ModEntityTypes.MINI_PEKKA, 5, 1);
    public static final RegistryObject<Item> VALKYRIE_CARD = registerCard("valkyrie_card", ModEntityTypes.VALKYRIE, 5, 1);
    public static final RegistryObject<Item> SKELETONS_CARD = registerCard("skeletons_card", ModEntityTypes.SKELETON_ROYALE, 1, 6);

    // ---------- Заклинания ----------
    public static final RegistryObject<Item> FIREBALL_SPELL = ITEMS.register("fireball_spell",
            () -> new FireballItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ARROWS_SPELL = ITEMS.register("arrows_spell",
            () -> new ArrowsItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> LIGHTNING_SPELL = ITEMS.register("lightning_spell",
            () -> new LightningItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ZAP_SPELL = ITEMS.register("zap_spell",
            () -> new ZapItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> POISON_SPELL = ITEMS.register("poison_spell",
            () -> new PoisonItem(new Item.Properties().stacksTo(16)));

    private static RegistryObject<Item> registerCard(String name,
                                                     Supplier<? extends EntityType<? extends LivingEntity>> troopType,
                                                     int elixirCost, int spawnCount) {
        return ITEMS.register(name, () -> new CardItem(troopType, elixirCost, spawnCount, new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
