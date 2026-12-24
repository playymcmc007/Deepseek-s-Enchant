package com.playymcmc007.DeepSeeksEnchant.item;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID)
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, DeepSeeksEnchant.MOD_ID);

    public static final DeferredHolder<Item, Item> REGURGITATED_FOOD = ITEMS.register("regurgitated_food",
            () -> new RegurgitatedFoodItem(new Item.Properties()
                    .food(new FoodProperties.Builder() // 必须保留基础FoodProperties
                            .nutrition(0) // 设为0，实际值由动态逻辑覆盖
                            .saturationModifier(0)
                            .alwaysEdible() // 允许在任何饱食度下食用
                            .build())
                    .stacksTo(16)
            ));

    public static final DeferredHolder<Item, Item> GENERATE_DECEPTION = ITEMS.register("generate_deception",
            () -> new GenerateDeceptionItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)));

    @SubscribeEvent
    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(REGURGITATED_FOOD.get());
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(GENERATE_DECEPTION.get());
        }
    }
}
