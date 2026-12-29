package com.elementalmastery.network;

import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.capability.StatType;
import com.elementalmastery.progression.AttributeHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AllocateStatPacket(int stat) {
    public static void encode(AllocateStatPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.stat);
    }

    public static AllocateStatPacket decode(FriendlyByteBuf buffer) {
        return new AllocateStatPacket(buffer.readVarInt());
    }

    public static void handle(AllocateStatPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        StatType type = StatType.byIndex(packet.stat);
        if (player != null && type != null) {
            ModCapabilities.get(player).ifPresent(data -> {
                if (data.allocate(type)) {
                    AttributeHelper.apply(player, data);
                    ModNetwork.sync(player);
                }
            });
        }
        context.get().setPacketHandled(true);
    }
}
