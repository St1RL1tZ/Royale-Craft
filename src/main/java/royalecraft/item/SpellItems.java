package royalecraft.item;

import royalecraft.entity.ModEntityTypes;
import royalecraft.entity.projectiles.ArrowEntity;
import royalecraft.entity.projectiles.FireballEntity;
import royalecraft.util.ElixirHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.area.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipComponent;
import net.minecraft.world.item.TooltipContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/**
 * Базовый класс для заклинаний (огненный шower, стрелы, молния, гром, яд).
 * Каждое заклинание стоит эликсир.
 */
public abstract class SpellItem extends Item {
    protected final int elixirCost;

    public SpellItem(int elixirCost, Properties properties) {
        super(properties);
        this.elixirCost = elixirCost;
    }

    public int getElixirCost() {
        return elixirCost;
    }
}

/**
 * Огненный шар — летит вперёд и наносит урон с piccoli взрывом при попадании.
 */
public class FireballItem extends SpellItem {
    public FireballItem(Properties properties) {
        super(6, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }
        if (!ElixirHelper.canSpend(player, elixirCost)) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        ElixirHelper.spend(player, elixirCost);
        player.getCooldowns().addCooldown(this, 60);

        Vec3 look = player.getLookAngle().normalize();
        FireballEntity fireball = new FireballEntity(ModEntityTypes.FIREBALL.get(), level);
        fireball.moveTo(player.getEyePosition());
        fireball.setDeltaMovement(look.scale(1.5D));
        level.addFreshEntity(fireball);
        level.playSound(null, player, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand));
    }
}

/**
 * Стрелы — несколько стрел взмывают ввысь и обрушиваются на область.
 */
public class ArrowsItem extends SpellItem {
    public ArrowsItem(Properties properties) {
        super(3, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }
        if (!ElixirHelper.canSpend(player, elixirCost)) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        ElixirHelper.spend(player, elixirCost);
        player.getCooldowns().addCooldown(this, 40);

        for (int i = 0; i < 7; i++) {
            ArrowEntity arrow = new ArrowEntity(ModEntityTypes.SPELL_ARROW.get(), level);
            Vec3 dir = new Vec3((level.random.nextDouble() - 0.5D) * 0.6D, 1.0D,
                    (level.random.nextDouble() - 0.5D) * 0.6D).normalize();
            arrow.moveTo(player.getX(), player.getY() + 1.5D, player.getZ());
            arrow.setDeltaMovement(dir.scale(1.2D));
            level.addFreshEntity(arrow);
        }
        level.playSound(null, player, SoundEvents.ENTITY_ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand));
    }
}

/**
 * Молния —瞬間ный удар по точке в линии взгляда.
 */
public class LightningItem extends SpellItem {
    public LightningItem(Properties properties) {
        super(6, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }
        if (!ElixirHelper.canSpend(player, elixirCost)) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        ElixirHelper.spend(player, elixirCost);
        player.getCooldowns().addCooldown(this, 80);

        Vec3 start = player.getEyePosition();
        Vec3 target = start.add(player.getLookAngle().scale(64.0D));
        HitResult hit = level.clip(new ClipContext(start, target,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = ((BlockHitResult) hit).getBlockPos();
            level.addFreshEntity(new net.minecraft.world.entity.weather.LightningBolt(
                    level, pos.getX(), pos.getY(), pos.getZ(), false));
            level.playSound(null, player, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand));
    }
}

/**
 * Гром — небольшой урон по всей области вокруг игрока.
 */
public class ZapItem extends SpellItem {
    public ZapItem(Properties properties) {
        super(2, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }
        if (!ElixirHelper.canSpend(player, elixirCost)) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        ElixirHelper.spend(player, elixirCost);
        player.getCooldowns().addCooldown(this, 20);

        var box = new net.minecraft.world.phys.AABB(player.blockPosition()).inflate(5.0D, 3.0D, 5.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target.isAlive() && target != player) {
                target.hurt(level.damageSources().playerAttack(player), 4.0F);
            }
        }
        level.playSound(null, player, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("royalecraft.spell.zap"), true);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand));
    }
}

/**
 * Яд — облако отравления вокруг игрока.
 */
public class PoisonItem extends SpellItem {
    public PoisonItem(Properties properties) {
        super(4, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }
        if (!ElixirHelper.canSpend(player, elixirCost)) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        ElixirHelper.spend(player, elixirCost);
        player.getCooldowns().addCooldown(this, 60);

        AreaEffectCloud cloud = new AreaEffectCloud(level, player.getX(), player.getY(), player.getZ());
        cloud.setRadius(4.0F);
        cloud.setDuration(20 * 12);
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 20 * 10, 1));
        level.addFreshEntity(cloud);
        level.playSound(null, player, SoundEvents.ENTITY_WITCH_DEATH, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand));
    }
}
