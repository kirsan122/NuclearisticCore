package kirsan122.nuclearisticcore.api.radiation;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.init.NCDamageTypes;
import kirsan122.nuclearisticcore.common.item.RadiationShieldArmorItem;
import kirsan122.nuclearisticcore.common.item.RadioactiveItem;
import kirsan122.nuclearisticcore.network.NCPacketHandler;
import kirsan122.nuclearisticcore.network.packet.SyncRadiationPacket;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NuclearisticCore.MOD_ID)
public class RadiationTicker {

    private static final float DAMAGE_THRESHOLD = 1000.0f;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide && event.player.tickCount % 20 == 0) {
            if (!(event.player instanceof ServerPlayer player)) {
                return;
            }

            if (player.isCreative() || player.isSpectator()) {
                return;
            }

            player.getCapability(RadiationProvider.RADIATION_CAP).ifPresent(rad -> {
                float oldRad = rad.getRadiation();
                float totalInventoryRadiation = 0.0f;

                for (ItemStack itemStack : player.getInventory().items) {
                    totalInventoryRadiation += getStackRadiation(itemStack);
                }
                for (ItemStack itemStack : player.getInventory().offhand) {
                    totalInventoryRadiation += getStackRadiation(itemStack);
                }

                if (totalInventoryRadiation > 0.0f) {
                    int totalResistancePercent = 0;
                    for (ItemStack armorStack : player.getArmorSlots()) {
                        if (armorStack.getItem() instanceof RadiationShieldArmorItem radiationArmor) {
                            totalResistancePercent += radiationArmor.getRadiationResistancePercent();
                        }
                    }
                    totalResistancePercent = Math.min(100, totalResistancePercent);

                    float finalRadiation = totalInventoryRadiation * ((100 - totalResistancePercent) / 100.0f);
                    if (finalRadiation > 0.0f) {
                        rad.addRadiation(finalRadiation);
                    }
                } else if (oldRad > 0.0f) {
                    rad.addRadiation(-0.01f);
                }

                float currentRad = rad.getRadiation();

                if (Float.compare(currentRad, oldRad) != 0) {
                    NCPacketHandler.sendToPlayer(new SyncRadiationPacket(currentRad), player);
                }

                if (currentRad >= DAMAGE_THRESHOLD) {
                    var registry = player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
                    var holder = registry.getHolderOrThrow(NCDamageTypes.RADIATION);
                    DamageSource radiationDamage = new DamageSource(holder);

                    player.hurt(radiationDamage, 2.0f);
                }
            });
        }
    }

    private static float getStackRadiation(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof RadioactiveItem radioactiveItem) {
            return radioactiveItem.getRadiationSpeed() * stack.getCount();
        }
        return 0.0f;
    }
}
