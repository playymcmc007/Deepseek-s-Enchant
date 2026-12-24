package com.playymcmc007.DeepSeeksEnchant.item;

import com.playymcmc007.DeepSeeksEnchant.util.StackData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 反刍食物：1.21 里食物的数值来自 DataComponents.FOOD，因此不再覆写 getFoodProperties，
 * 而是在生成物品时把“原食物的一半营养/饱和度”写进组件，这里只负责显示来源提示。
 */
public class RegurgitatedFoodItem extends Item {
    /** 记录来源物品 ID 的自定义数据键。 */
    public static final String SOURCE_ITEM_KEY = "SourceItem";

    public RegurgitatedFoodItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        CompoundTag tag = StackData.get(stack);
        if (tag.contains(SOURCE_ITEM_KEY)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(SOURCE_ITEM_KEY));
            Item source = id == null ? null : BuiltInRegistries.ITEM.get(id);
            if (source != null) {
                tooltip.add(Component.translatable("tooltip.deepseeksenchant.regurgitated_food.source",
                        Component.translatable(source.getDescriptionId())));
                return;
            }
        }
        tooltip.add(Component.translatable("tooltip.deepseeksenchant.regurgitated_food.invalid"));
    }
}
