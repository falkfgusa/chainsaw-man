package com.example.chainsawmanmod.capability;

import javax.annotation.Nullable;

public enum DevilContract {
    // id, цена (HP, 2 HP = 1 сердце), занимает слотов, КД в тиках, есть ли активка
    FOX("fox_contract", 4, 1, 240, true),
    FUTURE("future_contract", 4, 1, 0, false),
    CURSE("curse_contract", 6, 1, 300, true),
    GHOST("ghost_contract", 4, 1, 200, true),
    DARKNESS("darkness_contract", 6, 1, 500, true),
    MASTER_HUNTER("master_hunter_contract", 6, 2, 160, true),
    ANGEL("angel_contract", 4, 1, 400, true),
    FALLING("falling_contract", 4, 1, 280, true);

    private final String id;
    private final int price;
    private final int slots;
    private final int cooldown;
    private final boolean active;

    DevilContract(String id, int price, int slots, int cooldown, boolean active) {
        this.id = id;
        this.price = price;
        this.slots = slots;
        this.cooldown = cooldown;
        this.active = active;
    }

    public String id() {
        return id;
    }

    public int price() {
        return price;
    }

    public int slots() {
        return slots;
    }

    public int cooldown() {
        return cooldown;
    }

    public boolean active() {
        return active;
    }

    /** Затемнение краёв экрана: 0 — нет. */
    public float darkening() {
        return this == MASTER_HUNTER ? 0.75F : this == GHOST ? 0.4F : 0F;
    }

    @Nullable
    public static DevilContract byId(String id) {
        for (DevilContract contract : values()) {
            if (contract.id.equals(id)) {
                return contract;
            }
        }
        return null;
    }
}
