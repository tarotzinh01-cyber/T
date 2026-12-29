package com.elementalmastery.network;

import com.elementalmastery.client.ClientElementalData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SyncDataPacket(CompoundTag tag) {
    public static void encode(SyncDataPacket packet, FriendlyByteBuf buffer) {
        buffer.writeNbt(packet.tag);
    }

    public static SyncDataPacket decode(FriendlyByteBuf buffer) {
        return new SyncDataPacket(buffer.readNbt());
    }

    public static void handle(SyncDataPacket packet, Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientElementalData.accept(packet.tag));
        context.get().setPacketHandled(true);
    }
}
