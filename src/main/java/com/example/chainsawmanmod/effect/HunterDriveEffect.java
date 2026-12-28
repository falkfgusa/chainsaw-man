package com.example.chainsawmanmod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Азарт Охотника: усиливает восстановление здоровья во время непрерывного боя. */
public class HunterDriveEffect extends MobEffect {
    public HunterDriveEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xB52B32);
    }
}
