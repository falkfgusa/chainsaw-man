package com.example.chainsawmanmod.capability;

import javax.annotation.Nullable;

public enum DevilContract {
    FOX("fox_contract"),
    FUTURE("future_contract");

    private final String id;

    DevilContract(String id) {
        this.id = id;
    }

    public String id() {
        return id;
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
