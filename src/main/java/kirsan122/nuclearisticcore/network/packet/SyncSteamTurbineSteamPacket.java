package kirsan122.nuclearisticcore.network.packet;

import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Created by kirsan122,
 * Data: 15.12.2026,
 * Time: 9:39
 */
public class SyncSteamTurbineSteamPacket {
    private final BlockPos pos;
    private final int steamPerTick;

    public SyncSteamTurbineSteamPacket(BlockPos pos, int steamPerTickValue) {
        this.pos = pos;
        this.steamPerTick = steamPerTickValue;
    }

    public SyncSteamTurbineSteamPacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.steamPerTick = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeInt(steamPerTick);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            if (player.distanceToSqr(pos.getCenter()) > 64.0) return;
            BlockEntity be = player.level().getBlockEntity(pos);
            if (be instanceof SteamTurbogeneratorBlockEntity entity) {
                entity.setSteamPerTick(steamPerTick);
                entity.setChanged();

                player.level().sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 3);
            }
        });
        ctx.setPacketHandled(true);
        return true;
    }
}
