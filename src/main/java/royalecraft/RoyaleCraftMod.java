package royalecraft;

import royalecraft.block.ModBlocks;
import royalecraft.item.ModCreativeTabs;
import royalecraft.entity.ModEntityTypes;
import royalecraft.item.ModItems;
import royalecraft.util.ElixirHelper;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * RoyaleCraft — контент по мотивам Clash Royale для Minecraft 1.21.1 (Forge).
 *
 * Карты войск, здания (пушка, ареная башня, сборщик эликсира), заклинания,
 * система эликсира и база под арену.
 */
@Mod(RoyaleCraftMod.MOD_ID)
public class RoyaleCraftMod {
    public static final String MOD_ID = "royalecraft";
    public static final Logger LOGGER = LogManager.getLogger();

    public RoyaleCraftMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Регистрация блоков, предметов, сущностей и творческой вкладки
        ModBlocks.BLOCKS.register(modBus);
        ModBlocks.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModEntityTypes.ENTITY_TYPES.register(modBus);

        modBus.addListener(this::commonSetup);

        LOGGER.info("RoyaleCraft mod initializing...");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        ElixirHelper.init();
    }
}
