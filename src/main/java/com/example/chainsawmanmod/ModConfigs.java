package com.example.chainsawmanmod;

import net.minecraftforge.common.ForgeConfigSpec;

/** chainsawmanmod-common.toml */
public final class ModConfigs {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue BLOCK_EXPLOSIONS;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue LOOT_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        BLOCK_EXPLOSIONS = builder
                .comment("Направленный взрыв Бомбы и разломы Клинка Апокалипсиса разрушают блоки")
                .define("blockExplosions", false);
        DAMAGE_MULTIPLIER = builder
                .comment("Множитель урона, который наносят гибриды и контракторы")
                .defineInRange("damageMultiplier", 1.0, 0.1, 10.0);
        LOOT_MULTIPLIER = builder
                .comment("Множитель шансов выпадения предметов мода")
                .defineInRange("lootChanceMultiplier", 1.0, 0.0, 10.0);
        SPEC = builder.build();
    }

    private ModConfigs() {
    }

    public static float damage() {
        return DAMAGE_MULTIPLIER.get().floatValue();
    }

    public static float loot() {
        return LOOT_MULTIPLIER.get().floatValue();
    }
}
