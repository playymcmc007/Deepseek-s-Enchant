package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Collection;

/**
 * 1.21 附魔已数据驱动：等级/成本/稀有度/是否宝藏由 data JSON 定义，这里只保留攻击命中后的额外伤害逻辑。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class AdvancementsBlessingEnchantment {

    private AdvancementsBlessingEnchantment() {
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!EnchantmentToggleConfig.ADVBLESSING_ENABLED.get()) {
            return;
        }
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().isClientSide()) {
            return;
        }
        int level = ModEnchantments.level(player.getMainHandItem(), ModEnchantments.ADVBLESSING);
        if (level <= 0) {
            return;
        }
        int completedAdvancements = getCompletedAdvancementsCount(player);
        float damageMultiplier = 1.0f + (level - 1 ) * 0.1f;
        float bonusDamage = (completedAdvancements / 10.0f) * damageMultiplier;
        // 原 doPostAttack 里是对目标再造成一次伤害，这里直接叠加到本次伤害，避免伤害事件递归触发
        event.setAmount(event.getAmount() + bonusDamage);
    }

    private static int getCompletedAdvancementsCount(ServerPlayer player) {
        int count = 0;
        Collection<AdvancementHolder> allAdvancements = player.server.getAdvancements().getAllAdvancements();
        for (AdvancementHolder advancement : allAdvancements) {
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
            if (progress.isDone()) {
                count++;
            }
        }
        return count;
    }
}
