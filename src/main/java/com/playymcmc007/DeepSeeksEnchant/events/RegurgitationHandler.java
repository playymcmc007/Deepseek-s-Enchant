package com.playymcmc007.DeepSeeksEnchant.events;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.enchantment.ModEnchantments;
import com.playymcmc007.DeepSeeksEnchant.item.ModItems;
import com.playymcmc007.DeepSeeksEnchant.item.RegurgitatedFoodItem;
import com.playymcmc007.DeepSeeksEnchant.util.StackData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public class RegurgitationHandler {
    private static final SoundEvent REGURGITATE_SOUND =
            SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(DeepSeeksEnchant.MOD_ID, "regurgitate")
            );

    private static final String FOOD_HISTORY_KEY = "RegurgitationFoodHistory";
    private static final int BASE_STORAGE = 3;

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (!EnchantmentToggleConfig.REGURGITATION_ENABLED.get()) {
            return;
        }
        if (event.getEntity() instanceof Player player &&
                event.getItem().has(DataComponents.FOOD) &&
                !event.getItem().getItem().equals(ModItems.REGURGITATED_FOOD.get())) {

            ItemStack chestArmor = player.getItemBySlot(EquipmentSlot.CHEST);
            int enchantLevel = ModEnchantments.level(chestArmor, ModEnchantments.REGURGITATION);
            if (enchantLevel > 0) {
                int maxStorage = BASE_STORAGE + (enchantLevel - 1);
                // 1.21 没有 ItemStack NBT，历史记录写入 CUSTOM_DATA
                StackData.update(chestArmor, tag -> {
                    ListTag history = tag.getList(FOOD_HISTORY_KEY, 10);
                    if (history.size() < maxStorage) {
                        CompoundTag foodTag = new CompoundTag();
                        foodTag.putString("id", BuiltInRegistries.ITEM.getKey(event.getItem().getItem()).toString());
                        foodTag.putInt("Count", event.getItem().getCount());
                        history.add(foodTag);
                        tag.put(FOOD_HISTORY_KEY, history);
                    }
                });
            }
        }
    }

    public static void regurgitate(Player player) {
        if (!EnchantmentToggleConfig.REGURGITATION_ENABLED.get()) {
            return;
        }
        Level level = player.level();
        ItemStack chestArmor = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chestArmor.isEmpty()) return;  // 确保胸甲存在

        CompoundTag tag = StackData.get(chestArmor);
        if (!tag.contains(FOOD_HISTORY_KEY)) return;

        ListTag history = tag.getList(FOOD_HISTORY_KEY, 10);
        if (history.isEmpty()) return;

        // 播放音效
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                REGURGITATE_SOUND,
                SoundSource.PLAYERS,
                1.0F,
                0.8F + player.getRandom().nextFloat() * 0.4F
        );

        // 获取最新食物数据
        CompoundTag foodTag = history.getCompound(history.size() - 1);
        ItemStack originalFood = foodFromTag(foodTag);
        FoodProperties foodProperties = originalFood.getFoodProperties(player);
        if (foodProperties == null) return;

        // 扣除饱食度和饱和度
        deductFoodStats(player, foodProperties);

        // 创建反刍物品
        ItemStack regurgitatedFood = createRegurgitatedFood(foodTag, foodProperties);

        // 生成掉落物
        spawnRegurgitationEffects(player, regurgitatedFood, originalFood);

        // 更新食物历史
        StackData.update(chestArmor, updated -> {
            ListTag updatedHistory = updated.getList(FOOD_HISTORY_KEY, 10);
            if (!updatedHistory.isEmpty()) {
                updatedHistory.remove(updatedHistory.size() - 1);
            }
            updated.put(FOOD_HISTORY_KEY, updatedHistory);
        });
    }

    private static void deductFoodStats(Player player, FoodProperties foodProperties) {
        FoodData foodData = player.getFoodData();
        int nutrition = foodProperties.nutrition();
        float saturation = foodProperties.saturation();

        // 扣除饱和度
        float currentSaturation = foodData.getSaturationLevel();
        if (currentSaturation >= saturation) {
            foodData.setSaturation(currentSaturation - saturation);
        } else {
            float remaining = saturation - currentSaturation;
            foodData.setSaturation(0);
            foodData.setFoodLevel(foodData.getFoodLevel() - (int) Math.ceil(remaining));
        }

        // 扣除饱食度
        int currentFoodLevel = foodData.getFoodLevel();
        if (currentFoodLevel >= nutrition) {
            foodData.setFoodLevel(currentFoodLevel - nutrition);
        } else {
            int remaining = nutrition - currentFoodLevel;
            foodData.setFoodLevel(0);
            player.hurt(player.damageSources().starve(), remaining);
        }
    }

    /** 由历史记录还原原食物物品（1.21 用物品注册表重建，避免 ItemStack 的 NBT 解析）。 */
    private static ItemStack foodFromTag(CompoundTag foodTag) {
        ResourceLocation id = ResourceLocation.tryParse(foodTag.getString("id"));
        Item item = id == null ? null : BuiltInRegistries.ITEM.get(id);
        if (item == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, Math.max(1, foodTag.getInt("Count")));
    }

    private static ItemStack createRegurgitatedFood(CompoundTag foodTag, FoodProperties original) {
        ItemStack regurgitatedFood = new ItemStack(ModItems.REGURGITATED_FOOD.get());
        // 1.21 食物数值来自 DataComponents.FOOD，这里写入“原食物的一半”
        regurgitatedFood.set(DataComponents.FOOD, new FoodProperties.Builder()
                .nutrition(Math.max(0, original.nutrition() / 2))
                .saturationModifier(Math.max(0, original.saturation() / 2))
                .alwaysEdible()
                .build());
        StackData.update(regurgitatedFood, tag ->
                tag.putString(RegurgitatedFoodItem.SOURCE_ITEM_KEY, foodTag.getString("id")));
        return regurgitatedFood;
    }

    private static void spawnRegurgitationEffects(Player player, ItemStack regurgitatedFood, ItemStack originalFood) {
        Level level = player.level();
        if (level.isClientSide()) return;

        Vec3 lookAngle = player.getLookAngle();
        Vec3 mouthPos = new Vec3(
                player.getX(),
                player.getEyeY() - 0.3,
                player.getZ()
        );

        // 生成掉落物
        ItemEntity entity = new ItemEntity(
                level,
                mouthPos.x,
                mouthPos.y,
                mouthPos.z,
                regurgitatedFood
        );
        entity.setPickUpDelay(40);
        entity.setDeltaMovement(
                lookAngle.x * 0.2,
                lookAngle.y * 0.2 + 0.1,
                lookAngle.z * 0.2
        );
        level.addFreshEntity(entity);

        // 添加粒子效果 (需要在客户端同步)
        if (level instanceof ServerLevel serverLevel) {
            if (originalFood.isEmpty()) {
                originalFood = regurgitatedFood; // 回退使用反刍食物本身
            }
                serverLevel.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, originalFood),
                        mouthPos.x,
                        mouthPos.y,
                        mouthPos.z,
                        20, // 一次性20个粒子
                        0.2, // x扩散范围
                        0.1, // y扩散范围
                        0.2, // z扩散范围
                        0 // 基础速度
                );
                serverLevel.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, regurgitatedFood),
                        mouthPos.x,
                        mouthPos.y,
                        mouthPos.z,
                        20, // 一次性20个粒子
                        0.2, // x扩散范围
                        0.1, // y扩散范围
                        0.2, // z扩散范围
                        0 // 基础速度
                );
        }
    }
}
