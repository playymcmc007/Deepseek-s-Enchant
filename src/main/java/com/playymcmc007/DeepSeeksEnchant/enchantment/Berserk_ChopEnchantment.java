package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class Berserk_ChopEnchantment {

    private Berserk_ChopEnchantment() {
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        if (!EnchantmentToggleConfig.BERSERK_CHOP_ENABLED.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player) || !(event.getTarget() instanceof LivingEntity)) {
            return;
        }
        Player player = (Player) event.getEntity();
        LivingEntity target = (LivingEntity) event.getTarget();

        if (!player.onGround()) return;

        ItemStack weapon = player.getMainHandItem();
        if (ModEnchantments.level(weapon, ModEnchantments.BERSERK_CHOP) <= 0) return;
        if (player.getAttackStrengthScale(1.0F) < 0.9F) return;

        Level level = player.level();
        Vec3 lookVec = player.getLookAngle().normalize();
        Vec3 startPos = player.getEyePosition(1.0F);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.7F);

        DamageSource damageSource = player.damageSources().playerAttack(player);
        float baseDamage = 9.0f;
        int enchantLevel = ModEnchantments.level(weapon, ModEnchantments.BERSERK_CHOP);

        double range = 5.0;
        double step = 0.5;
        double width = 1.5;

        for (double distance = 1.0; distance <= range; distance += step) {
            Vec3 checkPos = startPos.add(lookVec.scale(distance));

            if (level instanceof ServerLevel serverLevel) {

                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                        checkPos.x, checkPos.y, checkPos.z,
                        3, width, width, width, 0);
            }

            AABB hitBox = new AABB(
                    checkPos.x - width, checkPos.y - width, checkPos.z - width,
                    checkPos.x + width, checkPos.y + width, checkPos.z + width
            );

            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, hitBox)) {
                if (entity == player || entity == target || player.isAlliedTo(entity)) continue;

                float distanceFactor = (float)(1.0 - (distance / range) * 0.5); // 50%伤害衰减
                float damage = baseDamage * 0.5F * (1 + enchantLevel) * distanceFactor;
                entity.hurt(damageSource, damage);

                if (level.random.nextFloat() < 0.3F) {
                    AABB secondaryBox = new AABB(
                            entity.getX() - 2, entity.getY() - 2, entity.getZ() - 2,
                            entity.getX() + 2, entity.getY() + 2, entity.getZ() + 2
                    );

                    for (LivingEntity secondaryEntity : level.getEntitiesOfClass(LivingEntity.class, secondaryBox)) {
                        if (secondaryEntity != entity && secondaryEntity != player && !player.isAlliedTo(secondaryEntity)) {
                            secondaryEntity.hurt(damageSource, baseDamage * 0.2F * (1 + enchantLevel));
                        }
                    }
                }
            }
        }
    }
}
