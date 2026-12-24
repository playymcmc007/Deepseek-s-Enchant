package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 陆地游泳：胸甲专属，最高 I 级。
 * 1.21.1 起附魔改为数据驱动，等级、代价、稀有度等由
 * data/deepseeksenchant/enchantment/land_swimmer.json 描述，这里只保留姿态切换逻辑。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class LandSwimmerEnchantment {

    private LandSwimmerEnchantment() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!EnchantmentToggleConfig.LAND_SWIMMER_ENABLED.get()) {
            return;
        }

        Player player = event.getEntity();
        if (ModEnchantments.level(player.getItemBySlot(EquipmentSlot.CHEST), ModEnchantments.LAND_SWIMMER) > 0) {

            player.setPose(Pose.SWIMMING);
            player.setSwimming(true);
        }
    }
    @SubscribeEvent
    // 生物
    public static void onLivingTick(EntityTickEvent.Post event) {
        if (!EnchantmentToggleConfig.LAND_SWIMMER_ENABLED.get()) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (entity instanceof Player) return;
        if (ModEnchantments.level(entity.getItemBySlot(EquipmentSlot.CHEST), ModEnchantments.LAND_SWIMMER) > 0) {
            entity.setPose(Pose.SWIMMING);
            entity.setSwimming(true);
        }
    }
}
