package kirsan122.nuclearisticcore.network;

import kirsan122.nuclearisticcore.network.packet.PacketTogglePyrolysisMode;
import kirsan122.nuclearisticcore.network.packet.PacketUpdateConfig;
import kirsan122.nuclearisticcore.network.packet.PacketUpdateRedstone;
import kirsan122.nuclearisticcore.network.packet.SyncRadiationPacket;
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

        net.messageBuilder(PacketUpdateRedstone.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(PacketUpdateRedstone::new)
                .encoder(PacketUpdateRedstone::toBytes)
                .consumerMainThread(PacketUpdateRedstone::handle)
                .add();
        net.messageBuilder(PacketUpdateConfig.class, id())
                .encoder(PacketUpdateConfig::toBytes)
                .decoder(PacketUpdateConfig::new)
                .consumerMainThread(PacketUpdateConfig::handle)
                .add();
        net.messageBuilder(PacketTogglePyrolysisMode.class, id())
                .encoder(PacketTogglePyrolysisMode::toBytes)
                .decoder(PacketTogglePyrolysisMode::new)
                .consumerMainThread(PacketTogglePyrolysisMode::handle)
                .add();
        net.messageBuilder(SyncRadiationPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncRadiationPacket::toBytes)
                .decoder(SyncRadiationPacket::new)
                .consumerMainThread(SyncRadiationPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
