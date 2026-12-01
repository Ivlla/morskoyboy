package org.acivllas.morskoyboy.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundSource;
import org.acivllas.morskoyboy.MorskoyBoy;

public class RadioItem extends Item {
    public RadioItem(Properties properties) {
        super(properties);
    }

    // Изменяем анимацию удержания на натягивание лука (BOW)
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    // Срабатывает МГНОВЕННО, когда игрок зажимает ПКМ (включение рации)
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        // Воспроизводим звук включения рации в мире вокруг игрока
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                MorskoyBoy.RADIO_START.get(), SoundSource.PLAYERS, 0.8F, 1.0F);

        return InteractionResultHolder.consume(itemstack);
    }

    // Срабатывает МГНОВЕННО, когда игрок отпускает ПКМ (выключение рации)
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            // Воспроизводим звук выключения рации в мире вокруг игрока
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    MorskoyBoy.RADIO_STOP.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        }
    }
}