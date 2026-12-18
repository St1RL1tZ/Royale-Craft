package royalecraft.item;

import royalecraft.util.ElixirHelper;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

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
        level.playSound(null, player, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
