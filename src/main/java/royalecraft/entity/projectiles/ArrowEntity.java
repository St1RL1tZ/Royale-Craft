package royalecraft.entity.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Стрела заклинания "Стрелы". */
public class ArrowEntity extends SpellProjectile {
    public ArrowEntity(EntityType<? extends ArrowEntity> type, Level level) {
        super(type, level);
    }

    public ArrowEntity(EntityType<? extends ArrowEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    {
        this.damage = 3.0F;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.ARROW;
    }
}
