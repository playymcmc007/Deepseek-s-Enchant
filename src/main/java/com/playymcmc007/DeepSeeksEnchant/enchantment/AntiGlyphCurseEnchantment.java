package com.playymcmc007.DeepSeeksEnchant.enchantment;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.client.AntiGlyphStateHandler;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = DeepSeeksEnchant.MOD_ID, value = Dist.CLIENT)
public final class AntiGlyphCurseEnchantment {

    private AntiGlyphCurseEnchantment() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player != null) {
            boolean hasEnchant = hasAntiGlyph(player);
            AntiGlyphStateHandler.updateState(hasEnchant);
        }
    }

    /** 1.21 没有按附魔键读取生物附魔等级的等价方法，这里逐装备槽位检查。 */
    private static boolean hasAntiGlyph(Player player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (ModEnchantments.level(player.getItemBySlot(slot), ModEnchantments.ANTI_GLYPH) > 0) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        AntiGlyphStateHandler.reset();
    }

    @SubscribeEvent
    public static void onDimensionChange(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof Player) {
            AntiGlyphStateHandler.reset();
        }
    }

}
