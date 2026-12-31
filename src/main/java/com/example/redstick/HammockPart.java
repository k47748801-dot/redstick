package com.example.redstick;

import net.minecraft.util.StringIdentifiable;

public enum HammockPart implements StringIdentifiable {
    START, MIDDLE, END;

    @Override
    public String asString() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
