package com.playymcmc007.DeepSeeksEnchant.item;

import com.playymcmc007.DeepSeeksEnchant.enchantment.ModEnchantments;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class GenerateDeceptionItem extends Item {
    public GenerateDeceptionItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack itemInHand = player.getItemInHand(hand);

        if (!world.isClientSide) {
            ItemStack enchantedBook = new ItemStack(Items.ENCHANTED_BOOK);
            // 1.21 附魔书的附魔存放在 STORED_ENCHANTMENTS 组件里
            ModEnchantments.setStored(world.registryAccess(), enchantedBook,
                    ModEnchantments.DISGUISE_AND_DECEPTION, 1);

            if (!player.getInventory().add(enchantedBook)) {
                player.drop(enchantedBook, false);
            }
            itemInHand.shrink(1);
        }

        return InteractionResultHolder.sidedSuccess(itemInHand, world.isClientSide());
    }
}
