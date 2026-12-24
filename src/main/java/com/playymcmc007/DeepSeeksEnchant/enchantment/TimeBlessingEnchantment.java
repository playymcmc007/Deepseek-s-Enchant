package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 时间祝福：主手武器专属，最高 V 级，仅作为宝藏附魔出现。
 * 1.21.1 起附魔改为数据驱动，等级、代价、宝藏属性、互斥关系等由
 * data/deepseeksenchant/enchantment/time_blessing.json 描述，这里只保留命中后的额外伤害逻辑。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class TimeBlessingEnchantment {

    private TimeBlessingEnchantment() {
    }

    /** 1.21 已移除 Enchantment#doPostAttack，改由伤害事件驱动，数值逻辑保持不变。 */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!EnchantmentToggleConfig.TIMEBLESSING_ENABLED.get()) {
            return;
        }
        DamageSource source = event.getSource();
        // 只处理近战直接造成的伤害
        if (!(source.getDirectEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (attacker.level().isClientSide() || !(attacker.level() instanceof ServerLevel world)) {
            return;
        }
        int level = ModEnchantments.level(attacker.getMainHandItem(), ModEnchantments.TIMEBLESSING);
        if (level <= 0) {
            return;
        }

        long dayTime = world.getDayTime();
        long daysPassed = dayTime / 24000L;
        float damageMultiplier = 1.0f + (level - 1) * 0.1f;
        float bonusDamage = daysPassed * 0.1f * damageMultiplier;

        // 原 doPostAttack 里是对目标再造成一次伤害，这里直接叠加到本次伤害，避免伤害事件递归触发
        event.setAmount(event.getAmount() + bonusDamage);
    }
}
