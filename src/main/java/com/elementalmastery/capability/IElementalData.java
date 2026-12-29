package com.elementalmastery.capability;

import com.elementalmastery.element.ElementPower;
import com.elementalmastery.element.ElementType;
import net.minecraft.nbt.CompoundTag;

import java.util.Set;

public interface IElementalData {
    ElementType getElement();

    void setElement(ElementType element);

    int getKills();

    void setKills(int kills);

    Set<String> getUnlockedPowers();

    boolean isUnlocked(ElementPower power);

    boolean canUnlock(ElementPower power);

    void unlock(ElementPower power);

    void reset(ElementType newElement);

    CompoundTag save();

    void load(CompoundTag tag);
}
