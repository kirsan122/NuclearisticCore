package kirsan122.nuclearisticcore.network;

import kirsan122.nuclearisticcore.network.packet.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import static kirsan122.nuclearisticcore.NuclearisticCore.MOD_ID;

public class NCPacketHandler {
    public static SimpleChannel INSTANCE;
    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(MOD_ID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(UpdateRedstonePacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(UpdateRedstonePacket::new)
                .encoder(UpdateRedstonePacket::toBytes)
                .consumerMainThread(UpdateRedstonePacket::handle)
                .add();
        net.messageBuilder(UpdateConfigPacket.class, id())
                .encoder(UpdateConfigPacket::toBytes)
                .decoder(UpdateConfigPacket::new)
                .consumerMainThread(UpdateConfigPacket::handle)
                .add();
        net.messageBuilder(TogglePyrolysisModePacket.class, id())
                .encoder(TogglePyrolysisModePacket::toBytes)
                .decoder(TogglePyrolysisModePacket::new)
                .consumerMainThread(TogglePyrolysisModePacket::handle)
                .add();
        net.messageBuilder(SyncRadiationPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncRadiationPacket::toBytes)
                .decoder(SyncRadiationPacket::new)
                .consumerMainThread(SyncRadiationPacket::handle)
                .add();
        net.messageBuilder(SyncSteamTurbineSteamPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(SyncSteamTurbineSteamPacket::toBytes)
                .decoder(SyncSteamTurbineSteamPacket::new)
                .consumerMainThread(SyncSteamTurbineSteamPacket::handle)
                .add();
        net.messageBuilder(SyncSteamTurbineBladesPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(SyncSteamTurbineBladesPacket::toBytes)
                .decoder(SyncSteamTurbineBladesPacket::new)
                .consumerMainThread(SyncSteamTurbineBladesPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
