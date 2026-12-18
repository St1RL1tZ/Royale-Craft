package royalecraft.block;

import royalecraft.RoyaleCraftMod;
import royalecraft.item.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundType;
import net.minecraft.world.level.BlockReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Регистрация блоков и блок-сущностей мода.
 */
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, RoyaleCraftMod.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, RoyaleCraftMod.MOD_ID);

    // Ареная башня (архитектурный декоративный блок, основа под future-арену)
    public static final RegistryObject<Block> ARENA_TOWER = registerBlock("arena_tower",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(4.0F, 1200.0F)
                    .requiresCorrectToolForDrops()));

    // Пушка — стреляет ядрами по ближайшему врагу (требует пушку как EntityBlock)
    public static final RegistryObject<Block> CANNON = registerBlock("cannon",
            () -> new CannonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 1200.0F)
                    .noOcclusion()
                    .sound(SoundType.METAL)
                    .isRedstoneConductor((state, pos, reader) -> false)));

    // Сборщик эликсира — декоративный блок (будущий пассивный источник эликсира)
    public static final RegistryObject<Block> ELIXIR_COLLECTOR = registerBlock("elixir_collector",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 1200.0F)
                    .sound(SoundType.METAL)));

    // Блок-сущность пушки
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<CannonBlockEntity>> CANNON_BLOCK_ENTITY =
            registerBlockEntity("cannon", CannonBlockEntity::new, CANNON);

    private static RegistryObject<Block> registerBlock(String name, Supplier<Block> blockSupplier) {
        RegistryObject<Block> block = BLOCKS.register(name, blockSupplier);
        // Предмет блока (BlockItem) для творческой вкладки и крафта
        ModItems.ITEMS.register(name, () -> new net.minecraft.world.item.BlockItem(block.get(),
                new net.minecraft.world.item.Item.Properties()));
        return block;
    }

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<T>> registerBlockEntity(
            String name,
            net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier<T> factory,
            RegistryObject<Block> block) {
        return BLOCK_ENTITIES.register(name,
                () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(factory, block.get()).build(null));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
    }
}
