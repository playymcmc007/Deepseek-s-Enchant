package com.playymcmc007.DeepSeeksEnchant;

import com.playymcmc007.DeepSeeksEnchant.command.ChaosDamageCommand;
import com.playymcmc007.DeepSeeksEnchant.command.GiantTreeCommand;
import com.playymcmc007.DeepSeeksEnchant.config.ChaosDamageConfig;
import com.playymcmc007.DeepSeeksEnchant.config.EnchantmentToggleConfig;
import com.playymcmc007.DeepSeeksEnchant.effect.ModEffects;
import com.playymcmc007.DeepSeeksEnchant.enchantment.DeepdarksCallEnchantment;
import com.playymcmc007.DeepSeeksEnchant.feature.GiantTreeFeature;
import com.playymcmc007.DeepSeeksEnchant.item.ModItems;
import com.playymcmc007.DeepSeeksEnchant.network.NetworkHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(DeepSeeksEnchant.MOD_ID)
public class DeepSeeksEnchant {
    public static final String MOD_ID = "deepseeksenchant";
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MOD_ID);
    public static final DeferredHolder<Feature<?>, Feature<?>> GIANT_TREE = FEATURES.register("giant_tree",
            () -> new GiantTreeFeature(NoneFeatureConfiguration.CODEC));

    public DeepSeeksEnchant(IEventBus modEventBus, ModContainer modContainer) {
        FEATURES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        modEventBus.addListener(NetworkHandler::register);
        NeoForge.EVENT_BUS.register(this);
        EnchantmentToggleConfig.init(modContainer);
        ChaosDamageConfig.init(modContainer);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ChaosDamageCommand.register(event.getDispatcher());
        event.getDispatcher().register(GiantTreeCommand.register());
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        DeepdarksCallEnchantment.onPlayerMove(event.getEntity(), event.getEntity().level());
    }
}
