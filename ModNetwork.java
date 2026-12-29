package com.elementalmastery.network;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ModCapabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ElementalMastery.MODID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals);

    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SyncDataPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncDataPacket::encode)
                .decoder(SyncDataPacket::decode)
                .consumerMainThread(SyncDataPacket::handle)
                .add();
        CHANNEL.messageBuilder(AllocateStatPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AllocateStatPacket::encode)
                .decoder(AllocateStatPacket::decode)
                .consumerMainThread(AllocateStatPacket::handle)
                .add();
        CHANNEL.messageBuilder(UnlockSpellPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UnlockSpellPacket::encode)
                .decoder(UnlockSpellPacket::decode)
                .consumerMainThread(UnlockSpellPacket::handle)
                .add();
        CHANNEL.messageBuilder(EquipSpellPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(EquipSpellPacket::encode)
                .decoder(EquipSpellPacket::decode)
                .consumerMainThread(EquipSpellPacket::handle)
                .add();
        CHANNEL.messageBuilder(SelectSlotPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SelectSlotPacket::encode)
                .decoder(SelectSlotPacket::decode)
                .consumerMainThread(SelectSlotPacket::handle)
                .add();
        CHANNEL.messageBuilder(CastSpellPacket.class, id, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CastSpellPacket::encode)
                .decoder(CastSpellPacket::decode)
                .consumerMainThread(CastSpellPacket::handle)
                .add();
    }

    public static void sync(ServerPlayer player) {
        ModCapabilities.get(player).ifPresent(data ->
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncDataPacket(data.serializeNBT())));
    }
}
