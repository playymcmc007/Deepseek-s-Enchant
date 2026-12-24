package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.ChaosDamageConfig;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 1.21 附魔已数据驱动，附魔本体不再由类定义；这里只保留攻击命中后的混乱伤害逻辑。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class ChaosDamageEnchantment {
    private static final Random RANDOM = new Random();

    private ChaosDamageEnchantment() {
    }

    private static List<ResourceKey<DamageType>> getAllDamageTypes(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(Registries.DAMAGE_TYPE)
                .registryKeySet()
                .stream()
                .toList();
    }

    private static final ResourceKey<DamageType>[] DAMAGE_TYPE_KEYS = new ResourceKey[] {
            DamageTypes.ARROW,
            DamageTypes.BAD_RESPAWN_POINT,
            DamageTypes.CACTUS,
            DamageTypes.CRAMMING,
            DamageTypes.DROWN,
            DamageTypes.DRAGON_BREATH,
            DamageTypes.DRY_OUT,
            DamageTypes.EXPLOSION,
            DamageTypes.FALL,
            DamageTypes.FALLING_ANVIL,
            DamageTypes.FALLING_BLOCK,
            DamageTypes.FALLING_STALACTITE,
            DamageTypes.FIREBALL,
            DamageTypes.FIREWORKS,
            DamageTypes.FREEZE,
            DamageTypes.FLY_INTO_WALL,
            DamageTypes.FELL_OUT_OF_WORLD,
            DamageTypes.GENERIC,
            DamageTypes.GENERIC_KILL,
            DamageTypes.HOT_FLOOR,
            DamageTypes.IN_FIRE,
            DamageTypes.IN_WALL,
            DamageTypes.INDIRECT_MAGIC,
            DamageTypes.LAVA,
            DamageTypes.LIGHTNING_BOLT,
            DamageTypes.MAGIC,
            DamageTypes.MOB_ATTACK,
            DamageTypes.MOB_ATTACK_NO_AGGRO,
            DamageTypes.MOB_PROJECTILE,
            DamageTypes.ON_FIRE,
            DamageTypes.OUTSIDE_BORDER,
            DamageTypes.PLAYER_ATTACK,
            DamageTypes.PLAYER_EXPLOSION,
            DamageTypes.SONIC_BOOM,
            DamageTypes.STALAGMITE,
            DamageTypes.STARVE,
            DamageTypes.STING,
            DamageTypes.SWEET_BERRY_BUSH,
            DamageTypes.THORNS,
            DamageTypes.TRIDENT,
            DamageTypes.THROWN,
            DamageTypes.UNATTRIBUTED_FIREBALL,
            DamageTypes.WITHER,
            DamageTypes.WITHER_SKULL
    };

    private static float getBaseDamage(LivingEntity attacker, LivingEntity target, int level) {

        return (float)attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!EnchantmentToggleConfig.CHAOS_DAMAGE_ENABLED.get()) {
            return;
        }
        DamageSource source = event.getSource();
        // 只处理玩家近战直接造成的伤害；混乱伤害本身是间接伤害源，不会重复进入这里
        if (!(source.getDirectEntity() instanceof ServerPlayer attackingPlayer)) {
            return;
        }
        if (attackingPlayer.level().isClientSide()) {
            return;
        }

        LivingEntity livingTarget = event.getEntity();

        ItemStack weapon = attackingPlayer.getMainHandItem();
        if (!weapon.isEnchanted()) {
            return;
        }
        int enchantLevel = ModEnchantments.level(weapon, ModEnchantments.CHAOS_DAMAGE);
        if (enchantLevel <= 0) {
            return;
        }
        java.util.Map<ResourceKey<DamageType>, Integer> damageTypeCounts = new java.util.HashMap<>();
        float damageAmount = getBaseDamage(attackingPlayer, livingTarget, enchantLevel);
        int points = (int) damageAmount;

        for (int i = 0; i < points; i++) {
            ResourceKey<DamageType> randomDamageType = enchantLevel == 1
                    ? getVanillaRandomDamageType()  // Ⅰ级用原版
                    : getAllRandomDamageType(attackingPlayer.level().registryAccess()); // Ⅱ级用全部
            livingTarget.hurt(createDamageSource(attackingPlayer.level(), attackingPlayer, randomDamageType), 1.0F);
            damageTypeCounts.merge(randomDamageType, 1, Integer::sum);
        }
        if (ChaosDamageConfig.shouldShowDamageMessages()) {
            StringBuilder msg = new StringBuilder(
                    Component.translatable("message.deepseeksenchant.chaos_damage.header")
                            .withStyle(ChatFormatting.GOLD).getString() + "\n");

            Map<String, Integer> sourceCounts = new HashMap<>();

            damageTypeCounts.forEach((type, count) -> {
                ResourceLocation id = type.location();
                String source1 = id.getNamespace();
                String typeName = id.getPath();

                String prefix = Component.translatable(
                        source1.equals("minecraft") ?
                                "message.deepseeksenchant.source.vanilla" :
                                "message.deepseeksenchant.source.mod",
                        source1.equals("minecraft") ? "" : source1
                ).getString();

                msg.append(Component.translatable(
                        "message.deepseeksenchant.chaos_damage.entry",
                        prefix,
                        typeName,
                        count
                ).getString()).append("\n");

                sourceCounts.merge(source1, 1, Integer::sum);
            });

            StringBuilder sourceStats = new StringBuilder(
                    Component.translatable("message.deepseeksenchant.chaos_damage.sources_header")
                            .withStyle(ChatFormatting.GREEN).getString());

            sourceCounts.forEach((source1, count) -> {
                String color = source1.equals("minecraft") ? "§b" : "§d";
                sourceStats.append(color)
                        .append(source1)
                        .append("×")
                        .append(count)
                        .append(" §7| ");
            });

            if (!sourceCounts.isEmpty()) {
                sourceStats.setLength(sourceStats.length() - 3);
            }

            sourceStats.append(
                    Component.translatable(
                            "message.deepseeksenchant.chaos_damage.total_types",
                            damageTypeCounts.size()
                    ).getString());

            attackingPlayer.sendSystemMessage(Component.literal(msg.toString() + sourceStats));
        }
    }

    private static ResourceKey<DamageType> getVanillaRandomDamageType() {
        return DAMAGE_TYPE_KEYS[RANDOM.nextInt(DAMAGE_TYPE_KEYS.length)];
    }

    private static ResourceKey<DamageType> getAllRandomDamageType(RegistryAccess registryAccess) {
        List<ResourceKey<DamageType>> damageTypes = getAllDamageTypes(registryAccess);
        return damageTypes.get(RANDOM.nextInt(damageTypes.size()));
    }

    private static DamageSource createDamageSource(Level level, LivingEntity attacker, ResourceKey<DamageType> damageTypeKey) {
        // directEntity 传 null：混乱伤害属于间接伤害，避免再次命中本监听器造成递归
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageTypeKey),
                null,
                attacker);
    }

}
