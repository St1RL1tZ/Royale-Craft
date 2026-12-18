package royalecraft.entity;

import royalecraft.entity.projectiles.ArrowEntity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Войска Clash Royale. Каждое существо знает своего призывателя (ownerUUID) и
 * не атакует его. Цели — ближайшие игроки и враждебные мобы.
 */
public final class Troops {
    private Troops() {
    }

    /** Базовый класс войска. */
    public static class TroopEntity extends PathfinderMob {
        protected UUID ownerUUID;
        protected int shootCooldown;

        public TroopEntity(EntityType<? extends TroopEntity> type, Level level) {
            super(type, level);
        }

        protected void registerBaseGoals() {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
            this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                    this::isValidTarget));
        }

        protected boolean isValidTarget(LivingEntity target) {
            return target != null && target.isAlive() && !target.getUUID().equals(this.ownerUUID);
        }

        public void setOwner(UUID uuid) {
            this.ownerUUID = uuid;
        }

        public UUID getOwner() {
            return this.ownerUUID;
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (this.shootCooldown > 0) {
                this.shootCooldown--;
            }
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            if (this.ownerUUID != null) {
                tag.putUUID("OwnerUUID", this.ownerUUID);
            }
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.contains("OwnerUUID")) {
                this.ownerUUID = tag.getUUID("OwnerUUID");
            }
        }
    }

    // ---------- Рыцарь ----------
    public static class KnightEntity extends TroopEntity {
        public KnightEntity(EntityType<KnightEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }

    /** Лучник — стреляет из лука, если цель далеко. */
    public static class ArcherEntity extends TroopEntity {
        public ArcherEntity(EntityType<ArcherEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }

        @Override
        public void aiStep() {
            super.aiStep();
            LivingEntity target = this.getTarget();
            if (target != null && this.shootCooldown == 0) {
                double dist = this.distanceToSqr(target);
                if (dist > 4.0D && dist < 64.0D) {
                    Vec3 dir = target.getEyePosition().subtract(this.getEyePosition()).normalize();
                    ArrowEntity arrow = new ArrowEntity(ModEntityTypes.SPELL_ARROW.get(), this.level);
                    arrow.moveTo(this.getX(), this.getY() + this.getEyeHeight(), this.getZ());
                    arrow.setDeltaMovement(dir.scale(1.4D));
                    this.level.addFreshEntity(arrow);
                    this.shootCooldown = 40;
                    this.level.playSound(null, this, SoundEvents.ENTITY_ARROW_SHOOT, SoundSource.NEUTRAL,
                            1.0F, 1.0F / (this.level.random.nextFloat() * 0.4F + 0.8F));
                }
            }
        }
    }

    /** Гигант — танк, много здоровья, медленный. */
    public static class GiantEntity extends TroopEntity {
        public GiantEntity(EntityType<GiantEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }

    /** Гоблин — быстрый и хрупкий. */
    public static class GoblinEntity extends TroopEntity {
        public GoblinEntity(EntityType<GoblinEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }

    /** Копейщики — как гоблины, иная текстура. */
    public static class SpearGoblinEntity extends TroopEntity {
        public SpearGoblinEntity(EntityType<SpearGoblinEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }

    /** Миньоны — летают. */
    public static class MinionsEntity extends TroopEntity {
        public MinionsEntity(EntityType<MinionsEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
            this.setNoGravity(true);
        }
    }

    /** Mini P.E.K.K.A. — сильный урон, броня. */
    public static class MiniPEKKAEntity extends TroopEntity {
        public MiniPEKKAEntity(EntityType<MiniPEKKAEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }

    /** Валькирия — удар по площади (будущее развитие). */
    public static class ValkyrieEntity extends TroopEntity {
        public ValkyrieEntity(EntityType<ValkyrieEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }

    /** Скелеты — многочисленные, слабые. */
    public static class SkeletonEntity extends TroopEntity {
        public SkeletonEntity(EntityType<SkeletonEntity> type, Level level) {
            super(type, level);
            this.registerBaseGoals();
        }
    }
}
