package kirsan122.nuclearisticcore.network.packet;

import kirsan122.nuclearisticcore.api.radiation.RadiationProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Created by kirsan122,
 * Data: 22.11.2026,
 * Time: 15:17
 */
public class SyncRadiationPacket {
    private final float radiation;

    public SyncRadiationPacket(float radiation) {
        this.radiation = radiation;
    }

    public SyncRadiationPacket(FriendlyByteBuf buf) {
        this.radiation = buf.readFloat();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeFloat(this.radiation);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.getCapability(RadiationProvider.RADIATION_CAP)
                        .ifPresent(rad -> rad.setRadiation(this.radiation));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}


