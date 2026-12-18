package royalecraft.entity.projectiles;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Базовый снаряд заклинаний/зданий: летит直線но, наносит урон при попадании.
 */
public abstract class SpellProjectile extends ThrowableItem {
    protected float damage = 3.0F;

    public SpellProjectile(EntityType<? extends SpellProjectile> type, Level level) {
        super(type, level);
    }

    public SpellProjectile(EntityType<? extends SpellProjectile> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity target) {
            target.hurt(this.level.damageSources().mobAttack(this), this.damage);
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.level.playSound(null, result.getBlockPos(), SoundEvents.ENTITY_SNOWBALL_THROW,
                SoundSource.NEUTRAL, 0.5F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
        this.discard();
    }
}

/** Ядро пушки. */
public class CannonballEntity extends SpellProjectile {
    public CannonballEntity(EntityType<? extends CannonballEntity> type, Level level) {
        super(type, level);
    }

    public CannonballEntity(EntityType<? extends CannonballEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        this.damage = 5.0F;
        super.onHitEntity(result);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
    }
}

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
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
    }
}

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
}
