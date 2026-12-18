package royalecraft.entity;

import royalecraft.RoyaleCraftMod;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Регистрация атрибутов (здоровье, урон, скорость) custom-сущностей.
 * Событие приходит по МОД-шине.
 */
@EventBusSubscriber(modid = RoyaleCraftMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModEntityAttributes {

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        AttributeSupplier.Builder base = Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.ATTACK_SPEED, 1.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);

        event.put(ModEntityTypes.KNIGHT.get(), base.build());
        event.put(ModEntityTypes.ARCHER.get(), base.build());
        event.put(ModEntityTypes.GOBLIN.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.40D).add(Attributes.ATTACK_DAMAGE, 3.0D)
                        .add(Attributes.ATTACK_SPEED, 2.0D).add(Attributes.ARMOR, 0.0D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D).build());
        event.put(ModEntityTypes.SPEAR_GOBLIN.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.40D).add(Attributes.ATTACK_DAMAGE, 2.0D)
                        .add(Attributes.ATTACK_SPEED, 2.0D).add(Attributes.ARMOR, 0.0D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D).build());
        event.put(ModEntityTypes.MINION.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 14.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.30D).add(Attributes.ATTACK_DAMAGE, 4.0D)
                        .add(Attributes.ATTACK_SPEED, 1.0D).add(Attributes.ARMOR, 0.0D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D).build());
        event.put(ModEntityTypes.MINI_PEKKA.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 48.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.22D).add(Attributes.ATTACK_DAMAGE, 9.0D)
                        .add(Attributes.ATTACK_SPEED, 1.5D).add(Attributes.ARMOR, 2.0D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D).build());
        event.put(ModEntityTypes.GIANT.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 120.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.16D).add(Attributes.ATTACK_DAMAGE, 11.0D)
                        .add(Attributes.ATTACK_SPEED, 0.8D).add(Attributes.ARMOR, 4.0D)
                        .add(Attributes.FOLLOW_RANGE, 18.0D).build());
        event.put(ModEntityTypes.VALKYRIE.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.22D).add(Attributes.ATTACK_DAMAGE, 6.0D)
                        .add(Attributes.ATTACK_SPEED, 1.2D).add(Attributes.ARMOR, 1.0D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D).build());
        event.put(ModEntityTypes.SKELETON_ROYALE.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.30D).add(Attributes.ATTACK_DAMAGE, 2.0D)
                        .add(Attributes.ATTACK_SPEED, 2.0D).add(Attributes.ARMOR, 0.0D)
                        .add(Attributes.FOLLOW_RANGE, 14.0D).build());
    }
}
