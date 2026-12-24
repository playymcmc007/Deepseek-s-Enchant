package com.playymcmc007.DeepSeeksEnchant.client;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.util.StackData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 1.21 的 HUD 改由 LayeredDraw 图层渲染：在快捷栏之上注册一个自定义图层，
 * 每帧根据主手武器的 CUSTOM_DATA（CooldownEndTick / CooldownTicks）绘制冷却遮罩与倒计时。
 */
@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID, value = Dist.CLIENT)
public class SnipeCooldownRenderer {
    private static final int COOLDOWN_COLOR = 0x8047FF47;
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(DeepSeeksEnchant.MOD_ID, "snipe_cooldown");

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID, SnipeCooldownRenderer::renderCooldown);
    }

    private static void renderCooldown(GuiGraphics gui, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused() || !EnchantmentToggleConfig.SNIPE_ENABLED.get()) {
            return;
        }

        Player player = mc.player;
        if (player == null) {
            return;
        }

        ItemStack currentWeapon = player.getMainHandItem();
        if (currentWeapon.isEmpty()) {
            return;
        }

        CompoundTag tag = StackData.get(currentWeapon);
        if (!tag.contains("CooldownEndTick") || !tag.contains("CooldownTicks")) {
            return;
        }

        long remainingTicks = tag.getLong("CooldownEndTick") - player.level().getGameTime();
        if (remainingTicks <= 0) {
            return;
        }

        int totalTicks = tag.getInt("CooldownTicks");
        float progress = totalTicks > 0 ? (float) remainingTicks / totalTicks : 0f;

        String text = String.format("%.1fs", remainingTicks / 20f);
        renderCustomOverlay(gui, player, progress, text);
    }

    private static void renderCustomOverlay(GuiGraphics gui, Player player, float progress, String text) {
        int hotbarWidth = 182;
        int hotbarHeight = 22;
        int guiWidth = gui.guiWidth();
        int guiHeight = gui.guiHeight();
        int hotbarX = (guiWidth - hotbarWidth) / 2;
        int hotbarY = guiHeight - hotbarHeight;

        int slotSize = 20;
        int selectedSlot = player.getInventory().selected;
        int slotX = hotbarX + selectedSlot * slotSize;

        int innerX = slotX + 3;
        int innerY = hotbarY + 3;
        int innerSize = 16;

        int progressHeight = (int)(innerSize * (1 - progress));
        gui.fill(
                innerX, innerY + progressHeight,
                innerX + innerSize, innerY + innerSize,
                COOLDOWN_COLOR
        );

        renderCrosshairText(gui, guiWidth, guiHeight, text);
    }

    private static void renderCrosshairText(GuiGraphics gui, int guiWidth, int guiHeight, String text) {
        Minecraft mc = Minecraft.getInstance();

        int centerX = guiWidth / 2;
        int centerY = guiHeight / 2;

        int textX = centerX - mc.font.width(text) / 2;
        int textY = centerY + 20;

        gui.drawString(
                mc.font,
                text,
                textX + 1, textY + 1,
                0x000000,
                false
        );
        gui.drawString(
                mc.font,
                text,
                textX, textY,
                0xFFFFFF,
                false
        );
    }
}
