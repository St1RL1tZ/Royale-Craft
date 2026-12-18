package royalecraft.item;

import royalecraft.entity.ModEntityTypes;
import royalecraft.entity.projectiles.ArrowEntity;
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
        level.playSound(null, player, SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
