package royalecraft.entity.projectiles;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Базовый снаряд заклинаний/зданий: летит прямолинейно, наносит урон при попадании.
 */
public abstract class SpellProjectile extends ThrowableItemProjectile {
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
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity target) {
            target.hurt(this.level.damageSources().thrown(this, this.getOwner()), this.damage);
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
