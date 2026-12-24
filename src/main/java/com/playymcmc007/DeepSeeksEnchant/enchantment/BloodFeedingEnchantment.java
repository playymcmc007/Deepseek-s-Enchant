package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class BloodFeedingEnchantment {

    private BloodFeedingEnchantment() {
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        if (ModEnchantments.level(event.getLeft(), ModEnchantments.BLOOD_FEEDING) > 0 ||
                ModEnchantments.level(event.getRight(), ModEnchantments.BLOOD_FEEDING) > 0) {
            event.setCanceled(true);
        }
    }

    public static boolean canFeed(Entity entity) {
        if (!(entity instanceof TamableAnimal)) return false;

        if (entity instanceof Wolf wolf) {
            return !wolf.isInSittingPose();
        }
        if (entity instanceof Cat cat) {
            return !cat.isLying();
        }
        return true;
    }

    public static boolean feedPet(Player player, ItemStack stack, LivingEntity pet, boolean force) {
        if (!(pet instanceof TamableAnimal tamePet)) return false;
        if (!tamePet.isTame() || tamePet.getOwner() != player) return false;
        if (pet.getHealth() >= pet.getMaxHealth()) return false;
        if (!force && !canFeed(pet)) return false;

        player.getCooldowns().addCooldown(Items.POTION, 40);
        float cost = Math.max(1.0f, player.getMaxHealth() * 0.1f);
        float healAmount = cost * 1.5f;

        if (player.getHealth() > cost) {
            player.hurt(player.damageSources().magic(), cost);
            pet.heal(healAmount);
            player.swing(InteractionHand.MAIN_HAND);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.5F, 0.8F);
            player.getCooldowns().addCooldown(Items.POTION, 40);
            return true;
        } else {
            pet.heal(player.getHealth() * 2.0f);
            player.hurt(player.damageSources().magic(), player.getHealth());
            return true;
        }
    }

    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class BloodFeedingEvents {
        @SubscribeEvent
        public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
            if (!EnchantmentToggleConfig.BLOOD_FEEDING_ENABLED.get()) {
                return;
            }
            Player player = event.getEntity();
            ItemStack stack = event.getItemStack();
            Entity target = event.getTarget();
            if (player.getCooldowns().isOnCooldown(Items.POTION)) {
                event.setCanceled(true);
                return;
            }
            if (ModEnchantments.level(stack, ModEnchantments.BLOOD_FEEDING) > 0 &&
                    target instanceof LivingEntity livingTarget) {

                boolean force = player.isShiftKeyDown();

                if (feedPet(player, stack, livingTarget, force)) {
                    event.setCanceled(true);
                }
            }
        }
    }
}
