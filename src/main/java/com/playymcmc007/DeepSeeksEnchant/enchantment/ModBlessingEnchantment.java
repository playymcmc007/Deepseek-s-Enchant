package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 模组祝福：武器专属，最高 V 级，宝藏附魔。
 * 1.21.1 起附魔改为数据驱动，等级、代价、互斥关系等由
 * data/deepseeksenchant/enchantment/mod_blessing.json 描述，这里只保留命中后的额外伤害逻辑。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class ModBlessingEnchantment {

    private ModBlessingEnchantment() {
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!EnchantmentToggleConfig.MODBLESSING_ENABLED.get()) {
            return;
        }
        DamageSource source = event.getSource();
        // 只处理近战直接造成的伤害
        if (!(source.getDirectEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (attacker.level().isClientSide()) {
            return;
        }
        int level = ModEnchantments.level(attacker.getMainHandItem(), ModEnchantments.MODBLESSING);
        if (level <= 0) {
            return;
        }

        int modCount = ModList.get().getMods().size() - 3;
        modCount = Math.max(modCount, 0);

        float damageMultiplier = 1.0f + (level - 1) * 0.1f;
        float bonusDamage = modCount * 0.1f * damageMultiplier;

        // 原 doPostAttack 里是对目标再造成一次伤害，这里直接叠加到本次伤害，避免伤害事件递归触发
        event.setAmount(event.getAmount() + bonusDamage);
    }
}
