package com.elementalmastery.capability;

import com.elementalmastery.element.ElementPower;
import com.elementalmastery.element.ElementType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ElementalData implements IElementalData {

    private ElementType element = ElementType.NONE;
    private int kills = 0;
    private final Set<String> unlocked = new HashSet<>();

    @Override
    public ElementType getElement() {
        return element;
    }

    @Override
    public void setElement(ElementType element) {
        this.element = element;
    }

    @Override
    public int getKills() {
        return kills;
    }

    @Override
    public void setKills(int kills) {
        this.kills = Math.max(0, kills);
    }

    @Override
    public Set<String> getUnlockedPowers() {
        return Collections.unmodifiableSet(unlocked);
    }

    @Override
    public boolean isUnlocked(ElementPower power) {
        return unlocked.contains(power.getId());
    }

    @Override
    public boolean canUnlock(ElementPower power) {
        if (element == ElementType.NONE || power.getElement() != element || isUnlocked(power)) {
            return false;
        }
        if (kills < power.getRequiredKills()) {
            return false;
        }
        if (power.getTier() == 1) {
            return true;
        }
        return isUnlocked(ElementPower.of(element, power.getTier() - 1));
    }

    @Override
    public void unlock(ElementPower power) {
        unlocked.add(power.getId());
    }

    @Override
    public void reset(ElementType newElement) {
        element = newElement;
        kills = 0;
        unlocked.clear();
    }

    @Override
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Element", element.name());
        tag.putInt("Kills", kills);
        ListTag list = new ListTag();
        for (String id : unlocked) {
            list.add(StringTag.valueOf(id));
        }
        tag.put("Unlocked", list);
        return tag;
    }

    @Override
    public void load(CompoundTag tag) {
        element = ElementType.byName(tag.getString("Element"));
        kills = tag.getInt("Kills");
        unlocked.clear();
        ListTag list = tag.getList("Unlocked", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            unlocked.add(list.getString(i));
        }
    }
}
