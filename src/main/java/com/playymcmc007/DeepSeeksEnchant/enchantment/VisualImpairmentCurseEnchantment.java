package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * 视力受损诅咒：头盔专属，最高 I 级，诅咒 + 宝藏附魔。
 * 1.21.1 起附魔改为数据驱动，等级、代价、诅咒属性等由
 * data/deepseeksenchant/enchantment/visual_impairment_curse.json 描述。
 */
public final class VisualImpairmentCurseEnchantment {

    @OnlyIn(Dist.CLIENT)
    public static boolean isEffectActive() {
        if (!EnchantmentToggleConfig.VISUAL_IMPAIRMENT_ENABLED.get()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;

        ItemStack helmet = mc.player.getItemBySlot(EquipmentSlot.HEAD);
        return ModEnchantments.level(helmet, ModEnchantments.VISUAL_IMPAIRMENT) > 0;
    }
}
