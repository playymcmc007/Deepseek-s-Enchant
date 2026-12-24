package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class DisguiseAndDeceptionCurseEnchantment {

    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class EventHandler {
        @SubscribeEvent
        public static void onItemUsed(PlayerEvent.BreakSpeed event) {
            if (!EnchantmentToggleConfig.DISGUISE_AND_DECEPTION_ENABLED.get()) {
                return;
            }
            ItemStack stack = event.getEntity().getMainHandItem();
            if (stack != null && stack.isDamaged()) {
                checkDurabilityAndReveal(stack, event.getEntity());
            }
        }

        @SubscribeEvent
        public static void onEntityHurt(LivingDamageEvent.Post event) {
            if (!EnchantmentToggleConfig.DISGUISE_AND_DECEPTION_ENABLED.get()) {
                return;
            }
            if (event.getEntity() instanceof LivingEntity entity) {
                for (ItemStack stack : entity.getArmorSlots()) {
                    if (stack != null && stack.isDamaged()) {
                        checkDurabilityAndReveal(stack, entity);
                    }
                }
                checkDurabilityAndReveal(entity.getMainHandItem(), entity);
                checkDurabilityAndReveal(entity.getOffhandItem(), entity);
            }
        }

        @SubscribeEvent
        public static void onPlayerMine(PlayerEvent.BreakSpeed event) {
            if (!EnchantmentToggleConfig.DISGUISE_AND_DECEPTION_ENABLED.get()) {
                return;
            }
            Player player = event.getEntity();
            ItemStack stack = player.getMainHandItem();
            checkDurabilityAndReveal(stack, player);
        }

        private static void checkDurabilityAndReveal(ItemStack stack, LivingEntity entity) {
            if (stack == null || stack.isEmpty()) return;

            if (!ModEnchantments.has(stack, ModEnchantments.DISGUISE_AND_DECEPTION)) return;

            if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
                revealCurse(stack, entity);
            }
        }

        private static void revealCurse(ItemStack stack, LivingEntity entity) {
            // 1.21 中物品数据由数据组件承载，这里对应旧版的 setTag(null)：清空自定义数据与附魔
            if (stack.has(DataComponents.CUSTOM_DATA) || stack.has(DataComponents.CUSTOM_NAME)
                    || stack.has(DataComponents.ENCHANTMENTS) || stack.has(DataComponents.STORED_ENCHANTMENTS)) {
                int damage = stack.getDamageValue();
                boolean unbreakable = stack.has(DataComponents.UNBREAKABLE);
                stack.remove(DataComponents.CUSTOM_DATA);
                stack.remove(DataComponents.CUSTOM_NAME);
                stack.remove(DataComponents.ENCHANTMENTS);
                stack.remove(DataComponents.STORED_ENCHANTMENTS);
                if (stack.isDamageableItem()) {
                    stack.setDamageValue(damage);
                    if (unbreakable) {
                        stack.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
                    }
                }
            }

            if (entity instanceof Player) {
                Player player = (Player) entity;
                player.displayClientMessage(
                        Component.translatable("message.deepseeksenchant.deception.tip").withStyle(ChatFormatting.RED),
                        true
                );
            }
            stack.set(DataComponents.CUSTOM_NAME,
                    Component.translatable("message.deepseeksenchant.deception.name").withStyle(ChatFormatting.RED));
        }
    }
}
