package com.example.chainsawmanmod.item;

import net.minecraft.world.item.Tier;

/** Оружие Войны: временное, привязано к владельцу (правила как у копья Ангела). */
public class WarWeaponItem extends AngelSpearItem {
    /** 1 дубина, 2 копьё, 3 великий меч, 4 клинок апокалипсиса. */
    private final int rank;

    public WarWeaponItem(int rank, Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
        this.rank = rank;
    }

    public int rank() {
        return rank;
    }
}
