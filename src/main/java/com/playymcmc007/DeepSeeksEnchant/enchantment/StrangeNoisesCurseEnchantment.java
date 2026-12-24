package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 怪声诅咒：靴子专属，最高 I 级，诅咒附魔。
 * 1.21.1 起附魔改为数据驱动，等级、代价、诅咒属性等由
 * data/deepseeksenchant/enchantment/strange_noises_curse.json 描述。
 */
public final class StrangeNoisesCurseEnchantment {
    private static final Random RANDOM = new Random();
    private static List<SoundEvent> ALL_SOUND_EVENTS = null;
    private static final Map<UUID, double[]> PLAYER_LAST_POS = new ConcurrentHashMap<>();
    private static final Map<UUID, double[]> MOB_LAST_POS = new ConcurrentHashMap<>();

    private static List<SoundEvent> getAllSoundEvents() {
        if (ALL_SOUND_EVENTS == null) {
            ALL_SOUND_EVENTS = new ArrayList<>();
            BuiltInRegistries.SOUND_EVENT.stream().forEach(ALL_SOUND_EVENTS::add);
        }
        return ALL_SOUND_EVENTS;
    }

    private static SoundEvent getRandomSoundEvent() {
        List<SoundEvent> sounds = getAllSoundEvents();
        if (sounds.isEmpty()) {
            // 音效注册表为空时使用原版的“刻意空白”音效
            return SoundEvents.EMPTY;
        }
        return sounds.get(RANDOM.nextInt(sounds.size()));
    }


    @EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
    public static class SoundCurseHandler {
        private static final double MOVE_THRESHOLD = 0.2;

        @SubscribeEvent
        // 玩家
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!EnchantmentToggleConfig.STRANGE_NOISES_ENABLED.get()) {
                return;
            }

            Player player = event.getEntity();
            UUID uuid = player.getUUID();

            if (ModEnchantments.level(player.getItemBySlot(EquipmentSlot.FEET), ModEnchantments.STRANGE_NOISES_CURSE) > 0) {
                double[] lastPos = PLAYER_LAST_POS.computeIfAbsent(uuid, k -> new double[]{
                        player.getX(), player.getZ()
                });

                double dx = player.getX() - lastPos[0];
                double dz = player.getZ() - lastPos[1];

                if (dx*dx + dz*dz > MOVE_THRESHOLD * MOVE_THRESHOLD) {
                    playRandomSound(player);
                    lastPos[0] = player.getX();
                    lastPos[1] = player.getZ();
                }
            } else {
                PLAYER_LAST_POS.remove(uuid);
            }
        }

        @SubscribeEvent
        // 生物
        public static void onLivingTick(EntityTickEvent.Post event) {
            if (!EnchantmentToggleConfig.STRANGE_NOISES_ENABLED.get()) {
                return;
            }
            if (!(event.getEntity() instanceof LivingEntity entity)) return;
            if (entity instanceof Player) return;

            UUID uuid = entity.getUUID();

            if (ModEnchantments.level(entity.getItemBySlot(EquipmentSlot.FEET), ModEnchantments.STRANGE_NOISES_CURSE) > 0) {
                double[] lastPos = MOB_LAST_POS.computeIfAbsent(uuid, k -> new double[]{
                        entity.getX(), entity.getZ()
                });

                double dx = entity.getX() - lastPos[0];
                double dz = entity.getZ() - lastPos[1];

                if (dx*dx + dz*dz > MOVE_THRESHOLD * MOVE_THRESHOLD) {
                    playRandomSound(entity);
                    lastPos[0] = entity.getX();
                    lastPos[1] = entity.getZ();
                }
            } else {
                MOB_LAST_POS.remove(uuid);
            }
        }

        private static void playRandomSound(LivingEntity entity) {
            float randomPitch = 0.5f + RANDOM.nextFloat() * (2.0f - 0.5f);
            entity.playSound(getRandomSoundEvent(), 1.0F, randomPitch);
        }
    }
}
