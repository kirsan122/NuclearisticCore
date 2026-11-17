package kirsan122.nuclearisticcore.api;

import net.minecraftforge.items.ItemStackHandler;

public interface IUpgradableBE {
    ItemStackHandler getUpgradeSlots();

    default boolean isUpgradable() {
        return true;
    }
}


