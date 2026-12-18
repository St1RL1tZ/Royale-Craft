package royalecraft.item;

import royalecraft.entity.ModEntityTypes;
import royalecraft.entity.projectiles.FireballEntity;
import royalecraft.util.ElixirHelper;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Огненный шар — летит вперёд и наносит урон при попадании.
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
        fireball.moveTo(player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
        fireball.setDeltaMovement(look.scale(1.5D));
        level.addFreshEntity(fireball);
        level.playSound(null, player, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
