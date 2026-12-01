package kirsan122.nuclearisticcore.api.radiation;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.network.packet.SyncRadiationPacket;
import kirsan122.nuclearisticcore.network.NCPacketHandler;
import net.minecraft.core.Direction;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = NuclearisticCore.MOD_ID)
public class RadiationProvider implements ICapabilityProvider, INBTSerializable<Tag> {
    public static final Capability<IRadiation> RADIATION_CAP = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation IDENTIFIER = new ResourceLocation(NuclearisticCore.MOD_ID, "radiation");

    private final IRadiation backend = new Radiation();
    private final LazyOptional<IRadiation> optional = LazyOptional.of(() -> backend);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return RADIATION_CAP.orEmpty(cap, optional);
    }

    public void invalidate() {
        optional.invalidate();
    }

    @Override
    public Tag serializeNBT() {
        return FloatTag.valueOf(backend.getRadiation());
    }

    @Override
    public void deserializeNBT(Tag nbt) {
        if (nbt instanceof FloatTag floatTag) {
            backend.setRadiation(floatTag.getAsFloat());
        }
    }


    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            RadiationProvider provider = new RadiationProvider();
            event.addCapability(IDENTIFIER, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            event.getEntity().getCapability(RADIATION_CAP).ifPresent(newRad -> newRad.setRadiation(0.0f));
        } else {
            event.getOriginal().reviveCaps();
            event.getOriginal().getCapability(RADIATION_CAP).ifPresent(oldRad ->
                    event.getEntity().getCapability(RADIATION_CAP).ifPresent(newRad ->
                            newRad.setRadiation(oldRad.getRadiation())
                    )
            );
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        syncToClient(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncToClient(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncToClient(event.getEntity());
    }

    private static void syncToClient(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(RADIATION_CAP).ifPresent(rad ->
                    NCPacketHandler.sendToPlayer(new SyncRadiationPacket(rad.getRadiation()), serverPlayer)
            );
        }
    }
}
