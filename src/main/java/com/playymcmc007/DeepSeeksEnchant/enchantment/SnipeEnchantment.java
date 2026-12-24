package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.util.StackData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 狙击：主手武器专属，最高 I 级，仅作为宝藏附魔出现。
 * 1.21.1 起附魔改为数据驱动，等级、代价、宝藏属性等由
 * data/deepseeksenchant/enchantment/snipe.json 描述。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class SnipeEnchantment {
    private static final int KILLER_HIT = 6;
    private static final float MEGA_DAMAGE = 1000000.0F;
    private static final float BASE_COOLDOWN = 3.0F;
    private static final Map<ItemStack, Integer> ITEM_COOLDOWNS = Collections.synchronizedMap(new WeakHashMap<>());

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!EnchantmentToggleConfig.SNIPE_ENABLED.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getEntity();

        if (!(event.getTarget() instanceof LivingEntity target)) return;

        ItemStack weapon = player.getMainHandItem();
        if (ModEnchantments.level(weapon, ModEnchantments.SNIPE) <= 0) return;
        // 1.21 起 ItemStack 的 NBT 由数据组件取代，自定义数据统一通过 StackData 读写
        CompoundTag tag = StackData.get(weapon);
        long gameTime = player.level().getGameTime();
        if (tag.contains("CooldownEndTick") && gameTime < tag.getLong("CooldownEndTick")) {
            event.setCanceled(true);
            return;
        }

        int hits = tag.getInt("SnipeHits");
        UUID lastTarget = tag.hasUUID("LastTarget") ? tag.getUUID("LastTarget") : null;

        if (!target.getUUID().equals(lastTarget)) {
            hits = 0;
        }

        if (++hits >= KILLER_HIT) {
            target.hurt(target.damageSources().playerAttack(player), MEGA_DAMAGE);
            hits = 0;
            player.playSound(SoundEvents.TOTEM_USE, 1.0F, 1.0F);
            for (int i = 0; i < 8; i++) {
                double xSpeed = (player.level().random.nextDouble() * 1.8) + 0.2;
                double zSpeed = (player.level().random.nextDouble() * 1.8) + 0.2;
                player.level().addParticle(
                        ParticleTypes.SONIC_BOOM,
                        target.getX(), target.getY() + target.getBbHeight()/2, target.getZ(),
                        xSpeed, 0.2, zSpeed
                );
            }
        }
        final int newHits = hits;

        float cooldownSeconds = Math.max(1.0F, (target.getHealth() / 10) * BASE_COOLDOWN);
        final int cooldownTicks = (int)(cooldownSeconds * 20);
        StackData.update(weapon, data -> {
            data.putUUID("LastTarget", target.getUUID());
            data.putInt("SnipeHits", newHits);
            data.putLong("CooldownEndTick", gameTime + cooldownTicks);
            data.putInt("CooldownTicks", cooldownTicks);
        });
    }
}
