package royalecraft.entity;

import royalecraft.RoyaleCraftMod;
import royalecraft.entity.projectiles.ArrowEntity;
import royalecraft.entity.projectiles.CannonballEntity;
import royalecraft.entity.projectiles.FireballEntity;

import net.minecraft.core.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Типы сущностей: войска Clash Royale и снаряды зданий/заклинаний.
 */
public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RoyaleCraftMod.MOD_ID);

    private static <T extends LivingEntity> RegistryObject<EntityType<T>> troop(String name,
                                                                                 EntityType.EntityFactory<T> factory,
                                                                                 float width, float height) {
        return register(name, () -> EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(width, height)
                .build(ResourceLocation.fromNamespaceAndPath(RoyaleCraftMod.MOD_ID, name)));
    }

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> missile(String name,
                                                                                                       EntityType.EntityFactory<T> factory,
                                                                                                       float width, float height) {
        return register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(width, height)
                .build(ResourceLocation.fromNamespaceAndPath(RoyaleCraftMod.MOD_ID, name)));
    }

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String name,
                                                                                                       Supplier<EntityType<T>> supplier) {
        return ENTITY_TYPES.register(name, supplier);
    }

    // Войска
    public static final RegistryObject<EntityType<Troops.KnightEntity>> KNIGHT =
            troop("knight", Troops.KnightEntity::new, 0.6F, 1.8F);
    public static final RegistryObject<EntityType<Troops.ArcherEntity>> ARCHER =
            troop("archer", Troops.ArcherEntity::new, 0.6F, 1.8F);
    public static final RegistryObject<EntityType<Troops.GiantEntity>> GIANT =
            troop("giant", Troops.GiantEntity::new, 1.4F, 3.2F);
    public static final RegistryObject<EntityType<Troops.GoblinEntity>> GOBLIN =
            troop("goblin", Troops.GoblinEntity::new, 0.5F, 1.6F);
    public static final RegistryObject<EntityType<Troops.SpearGoblinEntity>> SPEAR_GOBLIN =
            troop("spear_goblin", Troops.SpearGoblinEntity::new, 0.5F, 1.6F);
    public static final RegistryObject<EntityType<Troops.MinionsEntity>> MINION =
            troop("minion", Troops.MinionsEntity::new, 0.4F, 0.8F);
    public static final RegistryObject<EntityType<Troops.MiniPEKKAEntity>> MINI_PEKKA =
            troop("mini_pekka", Troops.MiniPEKKAEntity::new, 0.8F, 2.2F);
    public static final RegistryObject<EntityType<Troops.ValkyrieEntity>> VALKYRIE =
            troop("valkyrie", Troops.ValkyrieEntity::new, 0.7F, 2.0F);
    public static final RegistryObject<EntityType<Troops.SkeletonEntity>> SKELETON_ROYALE =
            troop("skeleton_royale", Troops.SkeletonEntity::new, 0.4F, 0.8F);

    // Снаряды
    public static final RegistryObject<EntityType<CannonballEntity>> CANNONBALL =
            missile("cannonball", CannonballEntity::new, 0.25F, 0.25F);
    public static final RegistryObject<EntityType<FireballEntity>> FIREBALL =
            missile("fireball", FireballEntity::new, 0.3F, 0.3F);
    public static final RegistryObject<EntityType<ArrowEntity>> SPELL_ARROW =
            missile("spell_arrow", ArrowEntity::new, 0.2F, 0.2F);

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
