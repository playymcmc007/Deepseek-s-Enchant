package com.playymcmc007.DeepSeeksEnchant.enchantment;

/**
 * 全能守护：盾牌专属，最高 I 级，宝藏附魔。
 * 1.21.1 起附魔改为数据驱动，可附着的物品、等级、代价等由
 * data/deepseeksenchant/enchantment/omniguard.json 描述，这里只保留耐久倍率供事件逻辑使用。
 */
public final class OmniGuardEnchantment {

    private OmniGuardEnchantment() {
    }

    public static float getDurabilityMultiplier() {
        return 2.0f;
    }
}
