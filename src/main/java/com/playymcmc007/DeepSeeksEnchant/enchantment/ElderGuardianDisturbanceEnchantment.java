package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ElderGuardianDisturbanceEnchantment {

    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class AuraHandler {
        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!EnchantmentToggleConfig.ELDER_GUARDIAN_DISTURBANCE_ENABLED.get()) {
                return;
            }
            Player player = event.getEntity();
            Level level = player.level();

            if (level.isClientSide &&
                    ModEnchantments.level(player.getItemBySlot(EquipmentSlot.HEAD), ModEnchantments.ELDER_GUARDIAN_DISTURBANCE) > 0) {

                for (int i = 0; i < 3; i++) {
                    level.addParticle(
                            ParticleTypes.ELDER_GUARDIAN,
                            player.getX(),
                            player.getY() + player.getEyeHeight(),
                            player.getZ(),
                            0, 0, 0
                    );
                }
            }
        }
    }
}
