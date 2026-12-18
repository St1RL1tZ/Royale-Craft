package royalecraft.blockentity;

import royalecraft.block.ModBlocks;
import royalecraft.entity.ModEntityTypes;
import royalecraft.entity.projectiles.CannonballEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;

/**
 * Блочная сущность пушки: каждые несколько секунд ищет ближайшего игрока или
 * враждебного моба и стреляет в него ядром.
 */
public class CannonBlockEntity extends BlockEntity {
    private int shootCooldown = 0;

    public CannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.CANNON_BLOCK_ENTITY.get(), pos, state);
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (this.shootCooldown > 0) {
            this.shootCooldown--;
            return;
        }

        Vec3 center = Vec3.atCenterOf(pos).add(0.0D, 1.0D, 0.0D);
        AABB box = new AABB(center.x() - 0.5D, center.y() - 0.5D, center.z() - 0.5D,
                center.x() + 0.5D, center.y() + 0.5D, center.z() + 0.5D).inflate(10.0D, 6.0D, 10.0D);

        LivingEntity target = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!(candidate instanceof Player) && !(candidate instanceof Monster)) {
                continue;
            }
            if (!candidate.isAlive()) {
                continue;
            }
            double distance = center.subtract(candidate.getEyePosition()).length();
            if (distance < bestDistance) {
                bestDistance = distance;
                target = candidate;
            }
        }

        if (target != null) {
            Vec3 dir = target.getEyePosition().subtract(center).normalize();
            CannonballEntity ball = new CannonballEntity(ModEntityTypes.CANNONBALL.get(), level);
            ball.moveTo(center.x(), center.y(), center.z());
            ball.setDeltaMovement(dir.scale(1.0D));
            level.addFreshEntity(ball);
            this.shootCooldown = 100; // примерно 5 секунд между выстрелами
            level.playSound(null, pos, SoundEvents.IRON_GOLEM_ATTACK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("ShootCooldown", this.shootCooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.shootCooldown = tag.getInt("ShootCooldown");
    }
}
