package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.ChaosDamageConfig;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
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
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.List;
import java.util.Random;

/**
 * 纯混乱伤害：武器专属，最高 II 级，宝藏附魔。
 * 1.21.1 起附魔改为数据驱动，等级、代价、稀有度与互斥关系等由
 * data/deepseeksenchant/enchantment/pure_chaos_damage.json 描述，这里只保留命中后的伤害逻辑。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public final class PureChaosDamageEnchantment {
    private static final Random RANDOM = new Random();

    private static final ResourceKey<DamageType>[] CURATED_VANILLA_TYPES = new ResourceKey[] {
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

    private PureChaosDamageEnchantment() {
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!EnchantmentToggleConfig.PURE_ENABLED.get()) {
            return;
        }
        // 原 doPostAttack 在目标已经被命中后触发，这里用 LivingDamageEvent.Post 对应同一时机；
        // 放在 Post 而不是 LivingIncomingDamageEvent，是为了让追加的伤害先经过无敌帧判定，避免事件递归。
        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity livingTarget = event.getEntity();
        if (attacker == livingTarget) {
            return;
        }
        if (attacker.level().isClientSide) {
            return;
        }
        int enchantLevel = ModEnchantments.level(attacker.getMainHandItem(), ModEnchantments.PURE);
        if (enchantLevel <= 0) {
            return;
        }

        ResourceKey<DamageType> damageType = (enchantLevel == 1)
                ? getRandomVanillaType()
                : getRandomGlobalType(attacker.level().registryAccess());

        float damageAmount = getAttackDamage(attacker);
        livingTarget.hurt(createDamageSource(attacker.level(), attacker, damageType), damageAmount);

        if (attacker instanceof ServerPlayer player && ChaosDamageConfig.shouldShowDamageMessages()) {
            sendDamageMessage(player, damageType, damageAmount);
        }
    }
    private static float getAttackDamage(LivingEntity entity) {
        return (float)entity.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private static void sendDamageMessage(ServerPlayer player, ResourceKey<DamageType> type, float damage) {
        ResourceLocation typeId = type.location();
        String namespace = typeId.getNamespace();
        String path = typeId.getPath();

        String header = Component.translatable("message.deepseeksenchant.pure_chaos.header").getString();
        String typePrefix = namespace.equals("minecraft")
                ? Component.translatable("message.deepseeksenchant.source.vanilla").getString()
                : Component.translatable("message.deepseeksenchant.source.mod", namespace).getString();
        String typeLine = Component.translatable("message.deepseeksenchant.pure_chaos.type",
                typePrefix, path.toUpperCase()).getString();
        String damageLine = Component.translatable("message.deepseeksenchant.pure_chaos.damage",
                String.format("%.1f", damage)).getString();

        String message = String.format("%s\n%s\n%s",
                header, typeLine, damageLine);

        player.sendSystemMessage(Component.literal(message));
    }

    private static ResourceKey<DamageType> getRandomVanillaType() {
        return CURATED_VANILLA_TYPES[RANDOM.nextInt(CURATED_VANILLA_TYPES.length)];
    }

    private static ResourceKey<DamageType> getRandomGlobalType(RegistryAccess access) {
        List<ResourceKey<DamageType>> allTypes = access.registryOrThrow(Registries.DAMAGE_TYPE)
                .registryKeySet()
                .stream()
                .toList();
        return allTypes.get(RANDOM.nextInt(allTypes.size()));
    }

    private static DamageSource createDamageSource(Level level, LivingEntity attacker, ResourceKey<DamageType> type) {
        return new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(type),
                // directEntity 传 null：该伤害是间接伤害，避免再次命中本监听器造成递归
                null,
                attacker
        );
    }
}
