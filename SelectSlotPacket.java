package com.elementalmastery.network;

import com.elementalmastery.capability.ModCapabilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SelectSlotPacket(int slot) {
    public static void encode(SelectSlotPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.slot);
    }

    public static SelectSlotPacket decode(FriendlyByteBuf buffer) {
        return new SelectSlotPacket(buffer.readVarInt());
    }

    public static void handle(SelectSlotPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            ModCapabilities.get(player).ifPresent(data -> {
                data.setSelectedSlot(packet.slot);
                ModNetwork.sync(player);
            });
        }
        context.get().setPacketHandled(true);
    }
}
