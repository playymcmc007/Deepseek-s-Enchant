package com.playymcmc007.DeepSeeksEnchant;

import com.playymcmc007.DeepSeeksEnchant.enchantment.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public class LootTableModifier {
    private static final ResourceLocation END_CITY_LOOT =
            ResourceLocation.withDefaultNamespace("chests/end_city_treasure");
    private static final ResourceLocation STRONGHOLD_LIBRARY =
            ResourceLocation.withDefaultNamespace("chests/stronghold_library");
    private static final ResourceLocation ANCIENT_CITY_LOOT =
            ResourceLocation.withDefaultNamespace("chests/ancient_city");

    @SubscribeEvent
    //权重是什么？能吃吗？
    public static void onLootTableLoad(LootTableLoadEvent event) {
        HolderLookup.Provider registries = event.getRegistries();
        if (event.getName().equals(STRONGHOLD_LIBRARY)) {
            addEnchantedBookPool(event, registries, "mod_blessing_pool", 0.1F, ModEnchantments.MODBLESSING);
            addEnchantedBookPool(event, registries, "advancements_blessing_pool", 0.1F, ModEnchantments.ADVBLESSING);
            addEnchantedBookPool(event, registries, "time_blessing_pool", 0.1F, ModEnchantments.TIMEBLESSING);
        }
        if (event.getName().equals(END_CITY_LOOT)) {
            addEnchantedBookPool(event, registries, "SplitPool", 0.2F, ModEnchantments.SPLIT);
            addEnchantedBookPool(event, registries, "SnipePool", 0.2F, ModEnchantments.SNIPE);
        }
        if (event.getName().equals(ANCIENT_CITY_LOOT)) {
            addEnchantedBookPool(event, registries, "Deepdark_pool", 0.5F, ModEnchantments.DEEPDARKSCALL);
        }
    }

    /** 1.21 的 EnchantRandomlyFunction 需要 Holder，注册表由战利品表加载事件提供。 */
    private static void addEnchantedBookPool(LootTableLoadEvent event, HolderLookup.Provider registries,
                                             String poolName, float chance,
                                             ResourceKey<Enchantment> enchantment) {
        Holder.Reference<Enchantment> holder = registries.lookupOrThrow(Registries.ENCHANTMENT)
                .get(enchantment)
                .orElse(null);
        if (holder == null) {
            return;
        }
        LootPool pool = LootPool.lootPool()
                .name(poolName)
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(Items.ENCHANTED_BOOK)
                        .apply(EnchantRandomlyFunction.randomEnchantment()
                                .withEnchantment(holder)
                        )
                )
                .build();
        event.getTable().addPool(pool);
    }
}
