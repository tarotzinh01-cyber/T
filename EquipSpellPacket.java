package com.elementalmastery.network;

import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.spell.Spell;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** spell = -1 esvazia o slot. */
public record EquipSpellPacket(int slot, int spell) {
    public static void encode(EquipSpellPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.slot);
        buffer.writeInt(packet.spell);
    }

    public static EquipSpellPacket decode(FriendlyByteBuf buffer) {
        return new EquipSpellPacket(buffer.readVarInt(), buffer.readInt());
    }

    public static void handle(EquipSpellPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            ModCapabilities.get(player).ifPresent(data -> {
                if (data.equip(packet.slot, Spell.byIndex(packet.spell))) {
                    ModNetwork.sync(player);
                }
            });
        }
        context.get().setPacketHandled(true);
    }
}
