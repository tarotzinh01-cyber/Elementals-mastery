package com.elementalmastery.element;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum ElementPower {
    ICE_1(ElementType.ICE, 1, 160),
    ICE_2(ElementType.ICE, 2, 240),
    ICE_3(ElementType.ICE, 3, 900),
    FIRE_1(ElementType.FIRE, 1, 40),
    FIRE_2(ElementType.FIRE, 2, 200),
    FIRE_3(ElementType.FIRE, 3, 900),
    LIGHTNING_1(ElementType.LIGHTNING, 1, 100),
    LIGHTNING_2(ElementType.LIGHTNING, 2, 240),
    LIGHTNING_3(ElementType.LIGHTNING, 3, 900),
    NATURE_1(ElementType.NATURE, 1, 400),
    NATURE_2(ElementType.NATURE, 2, 240),
    NATURE_3(ElementType.NATURE, 3, 1200),
    VOID_1(ElementType.VOID, 1, 80),
    VOID_2(ElementType.VOID, 2, 240),
    VOID_3(ElementType.VOID, 3, 900);

    private final ElementType element;
    private final int tier;
    private final int cooldownTicks;

    ElementPower(ElementType element, int tier, int cooldownTicks) {
        this.element = element;
        this.tier = tier;
        this.cooldownTicks = cooldownTicks;
    }

    public ElementType getElement() {
        return element;
    }

    public int getTier() {
        return tier;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public String getId() {
        return name().toLowerCase(Locale.ROOT);
    }

    public int getRequiredKills() {
        return switch (tier) {
            case 1 -> 5;
            case 2 -> 15;
            default -> 30;
        };
    }

    public Component getDisplayName() {
        return Component.translatable("power.elementalmastery." + getId());
    }

    public Component getDescription() {
        return Component.translatable("power.elementalmastery." + getId() + ".desc");
    }

    public static ElementPower of(ElementType element, int tier) {
        for (ElementPower power : values()) {
            if (power.element == element && power.tier == tier) {
                return power;
            }
        }
        return null;
    }
}
