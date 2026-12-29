package com.elementalmastery.network;

import com.elementalmastery.spell.SpellCasting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Leva o slot escolhido no cliente, para não depender da ordem de chegada da seleção. */
public record CastSpellPacket(int slot) {
    public static void encode(CastSpellPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.slot);
    }

    public static CastSpellPacket decode(FriendlyByteBuf buffer) {
        return new CastSpellPacket(buffer.readVarInt());
    }

    public static void handle(CastSpellPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            SpellCasting.tryCast(player, packet.slot);
        }
        context.get().setPacketHandled(true);
    }
}
