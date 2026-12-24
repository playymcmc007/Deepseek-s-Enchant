package com.playymcmc007.DeepSeeksEnchant.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            //暂未启用
            DeferredRegister.create(Registries.MOB_EFFECT, "deepseeksenchant");
}
