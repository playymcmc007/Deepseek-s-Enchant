package com.playymcmc007.DeepSeeksEnchant.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

/**
 * 1.20.5 起 ItemStack 的 NBT 被数据组件取代，旧代码里的 getTag/getOrCreateTag/setTag 在这里统一封装：
 * 自定义数据仍然写在 CUSTOM_DATA（原版保留的“自由 NBT”组件）里，行为与旧版一致。
 */
public final class StackData {
    private StackData() {
    }

    /** 读取自定义数据的一份拷贝（修改后需要用 {@link #update} 写回）。 */
    public static CompoundTag get(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static boolean has(ItemStack stack, String key) {
        return get(stack).contains(key);
    }

    /** 修改自定义数据并写回物品。 */
    public static void update(ItemStack stack, Consumer<CompoundTag> mutator) {
        stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> {
            CompoundTag tag = data.copyTag();
            mutator.accept(tag);
            return CustomData.of(tag);
        });
    }

    public static void remove(ItemStack stack, String key) {
        update(stack, tag -> tag.remove(key));
    }
}
