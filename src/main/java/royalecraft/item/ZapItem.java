package royalecraft.item;

import royalecraft.util.ElixirHelper;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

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

        AABB box = new AABB(player.blockPosition()).inflate(5.0D, 3.0D, 5.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target.isAlive() && target != player) {
                target.hurt(level.damageSources().playerAttack(player), 4.0F);
            }
        }
        level.playSound(null, player, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("royalecraft.spell.zap"), true);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
