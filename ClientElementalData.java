package com.elementalmastery.client;

import com.elementalmastery.capability.ElementalData;
import com.elementalmastery.capability.IElementalData;
import net.minecraft.nbt.CompoundTag;

/** Cópia local (só leitura para a interface) dos dados enviados pelo servidor. */
public final class ClientElementalData {
    private static ElementalData data = new ElementalData();

    private ClientElementalData() {
    }

    public static IElementalData get() {
        return data;
    }

    public static void accept(CompoundTag tag) {
        if (tag != null) {
            data.deserializeNBT(tag);
        }
    }

    public static void reset() {
        data = new ElementalData();
    }
}
