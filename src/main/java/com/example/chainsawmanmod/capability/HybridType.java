package com.example.chainsawmanmod.capability;

import java.util.Locale;

/** Класс гибрида. NONE: обычный человек. */
public enum HybridType {
    NONE, CHAINSAW, BOMB, CROSSBOW;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Есть ли у класса боевая форма (арбалет пока без неё). */
    public boolean hasForm() {
        return this == CHAINSAW || this == BOMB;
    }

    public static HybridType byId(String id) {
        for (HybridType type : values()) {
            if (type.id().equals(id)) {
                return type;
            }
        }
        return NONE;
    }
}
