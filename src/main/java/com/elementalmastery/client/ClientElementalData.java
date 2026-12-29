package com.elementalmastery.client;

import com.elementalmastery.capability.ElementalData;
import com.elementalmastery.capability.IElementalData;
import net.minecraft.nbt.CompoundTag;

public final class ClientElementalData {

    private static final IElementalData DATA = new ElementalData();

    private ClientElementalData() {
    }

    public static IElementalData get() {
        return DATA;
    }

    public static void update(CompoundTag tag) {
        if (tag != null) {
            DATA.load(tag);
        }
    }

    public static void clear() {
        DATA.load(new CompoundTag());
    }
}
