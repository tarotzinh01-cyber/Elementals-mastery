package com.elementalmastery.element;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum ElementType {
    NONE("nenhum", 0xAAAAAA),
    ICE("gelo", 0x55AAFF),
    FIRE("fogo", 0xFF8800),
    LIGHTNING("raio", 0xFFEE33),
    NATURE("natureza", 0x44CC44),
    VOID("void", 0xAA44FF);

    private final String commandName;
    private final int color;

    ElementType(String commandName, int color) {
        this.commandName = commandName;
        this.color = color;
    }

    public String getCommandName() {
        return commandName;
    }

    public int getColor() {
        return color;
    }

    public Component getDisplayName() {
        return Component.translatable("element.elementalmastery." + name().toLowerCase(Locale.ROOT));
    }

    public static ElementType byCommandName(String name) {
        for (ElementType type : values()) {
            if (type.commandName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }

    public static ElementType byName(String name) {
        for (ElementType type : values()) {
            if (type.name().equals(name)) {
                return type;
            }
        }
        return NONE;
    }
}
