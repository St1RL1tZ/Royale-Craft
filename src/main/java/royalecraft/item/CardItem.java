package royalecraft.item;

import royalecraft.RoyaleCraftMod;
import royalecraft.entity.Troops.TroopEntity;
import royalecraft.util.ElixirHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipComponent;
import net.minecraft.world.item.TooltipContext;
import net.minecraft.world.level.Level;
import java.util.List;
import java.util.UUID;

/**
 * Карта призыва войска. При использовании тратит эликсир, ставит перезарядку
 * и спавнит выбранное существо перед игроком в сторону взгляда.
 */
public class CardItem extends Item {
    private final EntityType<? extends LivingEntity> troopType;
    private final int elixirCost;
    private final int spawnCount;

    public CardItem(EntityType<? extends LivingEntity> troopType, int elixirCost, int spawnCount, Properties properties) {
        super(properties);
        this.troopType = troopType;
        this.elixirCost = elixirCost;
        this.spawnCount = spawnCount;
    }

    public int getElixirCost() {
        return elixirCost;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }

        if (!ElixirHelper.canSpend(player, elixirCost)) {
            player.displayClientMessage(Component.translatable("royalecraft.not_enough_elixir"), true);
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }

        ElixirHelper.spend(player, elixirCost);
        player.getCooldowns().addCooldown(this, 40); // 2 секунды перезарядки

        // Спавнимь немного перед игроком, в сторону взгляда
        var look = player.getLookAngle().normalize();
        double x = player.getX() + look.x() * 3.0D;
        double y = player.getY() + 0.5D;
        double z = player.getZ() + look.z() * 3.0D;

        for (int i = 0; i < spawnCount; i++) {
            LivingEntity troop = (LivingEntity) troopType.create(level);
            if (troop == null) {
                continue;
            }
            troop.moveTo(x + (level.random.nextDouble() - 0.5D) * 1.5D,
                    y,
                    z + (level.random.nextDouble() - 0.5D) * 1.5D);
            if (troop instanceof TroopEntity t) {
                t.setOwner(player.getUUID());
            }
            level.addFreshEntity(troop);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_NOTE_BLOCK_PLING, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipComponent flag) {
        tooltip.add(Component.translatable("royalecraft.card.elixir_cost", elixirCost));
        tooltip.add(Component.translatable("royalecraft.card.cooldown_seconds", 2));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
