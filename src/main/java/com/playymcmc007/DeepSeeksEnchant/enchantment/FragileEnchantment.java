package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.util.StackData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class FragileEnchantment {
    public static final String FRAGILE_TAG = "FragileDurability";
    public static final int MAX_DURABILITY = 500;

    private static void processDurability(ItemStack stack, Player player, InteractionHand hand) {
        if (stack.isEmpty() || !EnchantmentToggleConfig.FRAGILE_ENABLED.get()) {
            return;
        }
        int currentDamage = getCurrentDamage(stack) + 1;
        setDamage(stack, currentDamage);

        if (currentDamage >= MAX_DURABILITY) {
            Item broken = stack.getItem();
            stack.shrink(1);
            player.onEquippedItemBroken(broken, LivingEntity.getSlotForHand(hand));
        }
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity().level().isClientSide) return;
        ItemStack stack = event.getItemStack();
        if (ModEnchantments.level(stack, ModEnchantments.FRAGILE) > 0) {
            processDurability(stack, event.getEntity(), event.getHand());
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getEntity().level().isClientSide) return;
        ItemStack stack = event.getEntity().getMainHandItem();
        if (ModEnchantments.level(stack, ModEnchantments.FRAGILE) > 0) {
            processDurability(stack, event.getEntity(), InteractionHand.MAIN_HAND);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer().level().isClientSide) return;
        ItemStack stack = event.getPlayer().getMainHandItem();
        if (ModEnchantments.level(stack, ModEnchantments.FRAGILE) > 0) {
            processDurability(stack, event.getPlayer(), InteractionHand.MAIN_HAND);
        }
    }

    public static int getCurrentDamage(ItemStack stack) {
        CompoundTag tag = StackData.get(stack);
        return tag.contains(FRAGILE_TAG) ? tag.getInt(FRAGILE_TAG) : 0;
    }

    public static void setDamage(ItemStack stack, int damage) {
        StackData.update(stack, tag -> tag.putInt(FRAGILE_TAG, damage));
        if (stack.isDamageableItem()) {
            stack.setDamageValue(damage);
        }
    }
}
