package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * 1.21.1 中附魔已改为数据驱动：附魔本体由 data/deepseeksenchant/enchantment/*.json 定义，
 * 这里只保留每个附魔的注册键（ResourceKey），供事件逻辑引用。
 */
public final class ModEnchantments {
    public static final ResourceKey<Enchantment> SPLIT = key("split");
    public static final ResourceKey<Enchantment> SNIPE = key("snipe");
    public static final ResourceKey<Enchantment> CHAOS_DAMAGE = key("chaos_damage");
    public static final ResourceKey<Enchantment> PURE = key("pure_chaos_damage");
    public static final ResourceKey<Enchantment> DDR = key("dance_dance_revolution");
    public static final ResourceKey<Enchantment> BERSERK_CHOP = key("berserk_chop");
    public static final ResourceKey<Enchantment> OMNIGUARD = key("omniguard");
    public static final ResourceKey<Enchantment> ADVBLESSING = key("advancements_blessing");
    public static final ResourceKey<Enchantment> MODBLESSING = key("mod_blessing");
    public static final ResourceKey<Enchantment> TIMEBLESSING = key("time_blessing");
    public static final ResourceKey<Enchantment> GRENADIER = key("grenadier");
    public static final ResourceKey<Enchantment> BLOOD_FEEDING = key("blood_feeding");
    public static final ResourceKey<Enchantment> IRON_HEAD = key("iron_head");
    public static final ResourceKey<Enchantment> ILLITERACY = key("illiteracy_curse");
    public static final ResourceKey<Enchantment> VISUAL_IMPAIRMENT = key("visual_impairment_curse");
    public static final ResourceKey<Enchantment> STRANGE_NOISES_CURSE = key("strange_noises_curse");
    public static final ResourceKey<Enchantment> ANTI_GLYPH = key("anti_glyph_curse");
    public static final ResourceKey<Enchantment> ROBBERY = key("robbery");
    public static final ResourceKey<Enchantment> GIANT_GROWTH = key("giant_growth");
    public static final ResourceKey<Enchantment> REGURGITATION = key("regurgitation");
    public static final ResourceKey<Enchantment> DIMENSIONAL_LOCK = key("dimensional_lock");
    public static final ResourceKey<Enchantment> DEEPDARKSCALL = key("deepdarkscall");
    public static final ResourceKey<Enchantment> LAND_SWIMMER = key("land_swimmer");
    public static final ResourceKey<Enchantment> ELDER_GUARDIAN_DISTURBANCE = key("elder_guardian_disturbance");
    public static final ResourceKey<Enchantment> DISGUISE_AND_DECEPTION = key("disguise_and_deception_curse");
    public static final ResourceKey<Enchantment> FRAGILE = key("fragile");
    public static final ResourceKey<Enchantment> BROKEN_ARROW = key("broken_arrow");
    public static final ResourceKey<Enchantment> LURE_MOB = key("lure_mob");

    private ModEnchantments() {
    }

    public static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(DeepSeeksEnchant.MOD_ID, name));
    }

    /** 读取物品上的附魔等级；附魔书存放在 STORED_ENCHANTMENTS 组件里，需要一并检查。 */
    public static int level(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        if (stack.isEmpty()) {
            return 0;
        }
        int level = level(stack, enchantment, DataComponents.ENCHANTMENTS);
        if (level > 0) {
            return level;
        }
        return level(stack, enchantment, DataComponents.STORED_ENCHANTMENTS);
    }

    private static int level(ItemStack stack, ResourceKey<Enchantment> enchantment,
                             DataComponentType<ItemEnchantments> componentType) {
        ItemEnchantments enchantments = stack.getOrDefault(componentType, ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().unwrapKey().filter(enchantment::equals).isPresent()) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    public static boolean has(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return level(stack, enchantment) > 0;
    }

    /** 移除物品上的指定附魔（1.21 没有 ItemStack#getEnchantmentLevel，也没有 EnchantmentHelper#setEnchantments）。 */
    public static void remove(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        remove(stack, enchantment, DataComponents.ENCHANTMENTS);
        remove(stack, enchantment, DataComponents.STORED_ENCHANTMENTS);
    }

    private static void remove(ItemStack stack, ResourceKey<Enchantment> enchantment,
                               DataComponentType<ItemEnchantments> componentType) {
        ItemEnchantments current = stack.getOrDefault(componentType, ItemEnchantments.EMPTY);
        if (current.isEmpty()) {
            return;
        }
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);
        for (Holder<Enchantment> holder : current.keySet()) {
            if (holder.unwrapKey().filter(enchantment::equals).isPresent()) {
                mutable.set(holder, 0);
            }
        }
        stack.set(componentType, mutable.toImmutable());
    }

    /** 给附魔书写入附魔（生成物品时使用）。 */
    public static void setStored(RegistryAccess registries, ItemStack stack,
                                 ResourceKey<Enchantment> enchantment, int enchantmentLevel) {
        registries.registryOrThrow(Registries.ENCHANTMENT).getHolder(enchantment).ifPresent(holder -> {
            ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(
                    stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
            mutable.set(holder, enchantmentLevel);
            stack.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());
        });
    }
}
