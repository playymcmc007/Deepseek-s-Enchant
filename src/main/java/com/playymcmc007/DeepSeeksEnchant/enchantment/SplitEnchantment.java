package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;

/**
 * 分裂：主手武器专属，最高 III 级，仅作为宝藏附魔出现。
 * 1.21.1 起附魔改为数据驱动，等级、代价、宝藏属性等由
 * data/deepseeksenchant/enchantment/split.json 描述。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class SplitEnchantment {
    private static final Map<UUID, List<SplitTarget>> PLAYER_TARGETS = new WeakHashMap<>();
    private static final Map<UUID, Integer> PLAYER_TIMERS = new WeakHashMap<>();

    /** 1.21 已移除 Enchantment#doPostAttack，改由攻击事件驱动，逻辑保持不变。 */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        int level = ModEnchantments.level(event.getEntity().getMainHandItem(), ModEnchantments.SPLIT);
        if (level <= 0) {
            return;
        }
        doPostAttack(event.getEntity(), event.getTarget(), level);
    }

    public static void doPostAttack(LivingEntity attacker, Entity target, int level) {
        if (!EnchantmentToggleConfig.SPLIT_ENABLED.get()) {
            return;
        }
        if (!attacker.level().isClientSide && target instanceof LivingEntity livingTarget) {
            UUID playerId = attacker.getUUID();
            if (!PLAYER_TARGETS.containsKey(playerId)) {
                PLAYER_TARGETS.put(playerId, new ArrayList<>());
            }
            PLAYER_TARGETS.get(playerId).add(new SplitTarget(livingTarget, false));
            PLAYER_TIMERS.put(playerId, getTickDelay(level));
        }
    }
    private static LivingEntity createEntityWithNBT(LivingEntity original) {
        LivingEntity newEntity = (LivingEntity) original.getType().create(original.level());
        if (newEntity != null) {
            CompoundTag nbt = new CompoundTag();
            original.saveWithoutId(nbt);
            nbt.remove("UUID");
            newEntity.load(nbt);
            newEntity.copyPosition(original);
            newEntity.setHealth(original.getHealth());
        }
        return newEntity;
    }
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!EnchantmentToggleConfig.SPLIT_ENABLED.get()) {
            PLAYER_TARGETS.remove(player.getUUID());
            PLAYER_TIMERS.remove(player.getUUID());
            return;
        }
        if (!player.level().isClientSide) {
            UUID playerId = player.getUUID();
            if (PLAYER_TIMERS.containsKey(playerId)) {
                int timer = PLAYER_TIMERS.get(playerId);
                if (timer <= 0) {
                    List<SplitTarget> targets = PLAYER_TARGETS.getOrDefault(playerId, new ArrayList<>());
                    List<SplitTarget> newTargets = new ArrayList<>();
                    int level = ModEnchantments.level(player.getMainHandItem(), ModEnchantments.SPLIT);
                    for (SplitTarget splitTarget : targets) {
                        LivingEntity target = splitTarget.entity();
                        boolean hasSplit = splitTarget.hasSplit();
                        if (target.isAlive()) {
                            if (!hasSplit) {
                                for (int i = 0; i < 2; i++) {
                                    LivingEntity newEntity = createEntityWithNBT(target);
                                    if (newEntity != null) {
                                        player.level().addFreshEntity(newEntity);
                                        newTargets.add(new SplitTarget(newEntity, false));
                                    }
                                }
                                newTargets.add(new SplitTarget(target, true));
                            } else {
                                newTargets.add(splitTarget);
                            }
                        }
                    }
                    PLAYER_TARGETS.put(playerId, newTargets);
                    PLAYER_TIMERS.put(playerId, getTickDelay(level));
                } else {
                    PLAYER_TIMERS.put(playerId, timer - 1);
                }
            }
        }
    }
    private static int getTickDelay(int level) {
        return (int) (40 * Math.pow(0.5, level - 1));
    }
    private record SplitTarget(LivingEntity entity, boolean hasSplit) {}
}
