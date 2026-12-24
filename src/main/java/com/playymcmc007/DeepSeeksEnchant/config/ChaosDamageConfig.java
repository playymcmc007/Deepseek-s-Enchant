package com.playymcmc007.DeepSeeksEnchant.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ChaosDamageConfig {
    private static ModConfigSpec.BooleanValue showDamageMessages;
    private static ModConfigSpec configSpec;

    public static void init(ModContainer modContainer) {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.translation("config.deepseeksenchant.chaos_damage")
                .push("chaos_damage");
        showDamageMessages = builder.translation("config.deepseeksenchant.chaos_damage.showDamageMessages")
                .comment("The damage type dealt is displayed in the chat box.")
                .define("showDamageMessages", true);

        builder.pop();
        configSpec = builder.build();

        modContainer.registerConfig(ModConfig.Type.COMMON, configSpec);
    }

    public static boolean shouldShowDamageMessages() {
        return showDamageMessages.get();
    }

    public static void setShowDamageMessages(boolean show) {
        showDamageMessages.set(show);
        showDamageMessages.save();
    }
}
