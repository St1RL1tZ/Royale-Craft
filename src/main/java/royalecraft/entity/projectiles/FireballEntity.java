package royalecraft.entity.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Огненный шар. */
public class FireballEntity extends SpellProjectile {
    public FireballEntity(EntityType<? extends FireballEntity> type, Level level) {
        super(type, level);
    }

    public FireballEntity(EntityType<? extends FireballEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    {
        this.damage = 6.0F;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }
}
