package com.elementalmastery.network;

import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.spell.Spell;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UnlockSpellPacket(int spell) {
    public static void encode(UnlockSpellPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.spell);
    }

    public static UnlockSpellPacket decode(FriendlyByteBuf buffer) {
        return new UnlockSpellPacket(buffer.readVarInt());
    }

    public static void handle(UnlockSpellPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        Spell spell = Spell.byIndex(packet.spell);
        if (player != null && spell != null) {
            ModCapabilities.get(player).ifPresent(data -> {
                if (data.unlock(spell)) {
                    ModNetwork.sync(player);
                }
            });
        }
        context.get().setPacketHandled(true);
    }
}
