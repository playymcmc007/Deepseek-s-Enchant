package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;

public final class DimensionalLockEnchantment {

    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class DimensionalLockHandler {
        @SubscribeEvent
        public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
            if (!EnchantmentToggleConfig.DIMENSIONAL_LOCK_ENABLED.get()) {
                return;
            }
            if (event.getEntity() instanceof net.minecraft.world.entity.player.Player player &&
                    ModEnchantments.level(player.getItemBySlot(EquipmentSlot.CHEST), ModEnchantments.DIMENSIONAL_LOCK) > 0) {
                event.setCanceled(true);
                player.displayClientMessage(
                        Component.translatable("message.deepseeksenchant.dim.tip"),
                        true
                );
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }
}
