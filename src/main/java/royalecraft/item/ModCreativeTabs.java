package royalecraft.item;

import royalecraft.RoyaleCraftMod;
import royalecraft.block.ModBlocks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Творческая вкладка мода со всем контентом Clash Royale.
 */
public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(ForgeRegistries.CREATIVE_MODE_TABS, RoyaleCraftMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> ROYALE_CRAFT_TAB = TABS.register("royale_craft",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.KNIGHT_CARD.get()))
                    .title(Component.translatable("itemGroup.royalecraft"))
                    .displayItems((features, output) -> {
                        // Здания
                        output.accept(ModBlocks.ARENA_TOWER.get());
                        output.accept(ModBlocks.CANNON.get());
                        output.accept(ModBlocks.ELIXIR_COLLECTOR.get());

                        // Карты войск
                        output.accept(ModItems.KNIGHT_CARD.get());
                        output.accept(ModItems.ARCHER_CARD.get());
                        output.accept(ModItems.GIANT_CARD.get());
                        output.accept(ModItems.GOBLIN_CARD.get());
                        output.accept(ModItems.SPEAR_GOBLINS_CARD.get());
                        output.accept(ModItems.MINIONS_CARD.get());
                        output.accept(ModItems.MINI_PEKKA_CARD.get());
                        output.accept(ModItems.VALKYRIE_CARD.get());
                        output.accept(ModItems.SKELETONS_CARD.get());

                        // Заклинания
                        output.accept(ModItems.FIREBALL_SPELL.get());
                        output.accept(ModItems.ARROWS_SPELL.get());
                        output.accept(ModItems.LIGHTNING_SPELL.get());
                        output.accept(ModItems.ZAP_SPELL.get());
                        output.accept(ModItems.POISON_SPELL.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
