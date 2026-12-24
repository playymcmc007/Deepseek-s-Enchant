package com.playymcmc007.DeepSeeksEnchant.events;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.enchantment.ModEnchantments;
import com.playymcmc007.DeepSeeksEnchant.util.StackData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public class BrokenArrowHandler {

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        Player player = event.getEntity();
        ItemStack weapon = event.getBow();
        if (!EnchantmentToggleConfig.BROKEN_ARROW_ENABLED.get()) {
            return;
        }
        if (!weapon.isEmpty() && (weapon.getItem() instanceof BowItem || weapon.getItem() instanceof CrossbowItem)) {
            int level = ModEnchantments.level(weapon, ModEnchantments.BROKEN_ARROW);
            if (level > 0) {
                if (player.getRandom().nextFloat() < 0.25f * level) {
                    event.setCanceled(true);

                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ITEM_BREAK,
                            net.minecraft.sounds.SoundSource.PLAYERS,
                            0.5F, 1.2F + player.getRandom().nextFloat() * 0.2F);

                    if (weapon.getItem() instanceof CrossbowItem) {
                        clearCrossbowState(weapon);
                    }
                    else if (weapon.getItem() instanceof BowItem && !player.getAbilities().instabuild) {
                        consumeArrowFromInventory(player);
                    }
                }
            }
        }
    }

    private static void clearCrossbowState(ItemStack crossbow) {
        if (crossbow.getItem() instanceof CrossbowItem) {
            // 1.21 弩的装填状态改由数据组件保存
            crossbow.remove(DataComponents.CHARGED_PROJECTILES);
            StackData.update(crossbow, tag -> {
                tag.remove("Charged");
                tag.remove("ChargedProjectiles");
                tag.remove("projectile_id");
                tag.remove("projectile_count");
            });
        }
    }

    private static void consumeArrowFromInventory(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof ArrowItem) {
                stack.shrink(1);
                break;
            }
        }
    }
}
