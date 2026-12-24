package com.playymcmc007.DeepSeeksEnchant.client;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.enchantment.ModEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Random;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID, value = Dist.CLIENT)
public class IlliteracyEffectHandler {
    private static final Random RANDOM = new Random();

    private static boolean hasIlliteracyCurse(Player player) {
        if (player == null || !EnchantmentToggleConfig.ILLITERACY_ENABLED.get()) {
            return false;
        }
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        return ModEnchantments.level(helmet, ModEnchantments.ILLITERACY) > 0;
    }

    private static Component obfuscateText(Component original) {
        String text = original.getString();
        StringBuilder obfuscated = new StringBuilder();

        for (char c : text.toCharArray()) {
            // 保留空格(0x20)和换行符等空白字符
            if (Character.isWhitespace(c)) {
                obfuscated.append(c);
                continue;
            }

            // 生成随机BMP字符(0x0000-0xFFFF)
            char randomChar;
            do {
                // 生成随机字符(0x0021-0xFFFD)
                randomChar = (char) (RANDOM.nextInt(0xFFFD - 0x0021 + 1) + 0x0021);

                // 排除条件:
                // 1. 控制字符(虽然0x0021-0x007F已经排除了大部分)
                // 2. 未定义字符(根据Character.isDefined)
                // 3. 代理对字符(0xD800-0xDFFF)
                // 4. 其他特定排除字符(如零宽空格等)
            } while (Character.isISOControl(randomChar) ||
                    !Character.isDefined(randomChar) ||
                    (randomChar >= 0xD800 && randomChar <= 0xDFFF) ||
                    isZeroWidthSymbol(randomChar));

            obfuscated.append(randomChar);
        }

        return Component.literal(obfuscated.toString())
                .withStyle(original.getStyle().withObfuscated(true));
    }

    // 检查零宽符号(可根据需要扩展)
    private static boolean isZeroWidthSymbol(char c) {
        return c == '\u200B' ||  // 零宽空格
                c == '\u200C' ||  // 零宽非连接符
                c == '\u200D' ||  // 零宽连接符
                c == '\uFEFF';   // 零宽无断空格
    }
    //物品Tooltip
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        Player player = Minecraft.getInstance().player;
        if (!EnchantmentToggleConfig.ILLITERACY_ENABLED.get() || !hasIlliteracyCurse(player)) {
            return;
        }
        event.getToolTip().replaceAll(IlliteracyEffectHandler::obfuscateText);
    }
    //命名实体
    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        Player player = Minecraft.getInstance().player;
        if (!EnchantmentToggleConfig.ILLITERACY_ENABLED.get() || !hasIlliteracyCurse(player)) {
            return;
        }
        event.setContent(obfuscateText(event.getContent()));
    }
    //聊天框
    @SubscribeEvent
    public static void onChatMessage(ClientChatReceivedEvent event) {
        Player player = Minecraft.getInstance().player;
        if (hasIlliteracyCurse(player) && EnchantmentToggleConfig.ILLITERACY_ENABLED.get()) {
            event.setMessage(obfuscateText(event.getMessage()));
        }
    }

    //屏蔽快捷栏物品名字（1.21 用 RenderGuiLayerEvent 取代 RenderGuiOverlayEvent）
    @SubscribeEvent
    public static void cancelItemNameRender(RenderGuiLayerEvent.Pre event) {
        Player player = Minecraft.getInstance().player;
        if (hasIlliteracyCurse(player) && EnchantmentToggleConfig.ILLITERACY_ENABLED.get()
                && event.getName().equals(VanillaGuiLayers.SELECTED_ITEM_NAME)) {
            event.setCanceled(true);
        }
    }
}
