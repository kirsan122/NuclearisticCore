package kirsan122.nuclearisticcore.api.energy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class DynamicEnergyStorage extends net.minecraftforge.energy.EnergyStorage {
    public DynamicEnergyStorage(int capacity, int maxTransfer) {
        super(capacity, maxTransfer);
    }

    public DynamicEnergyStorage(int capacity, int maxReceive, int maxExtract) {
        super(capacity, maxReceive, maxExtract);
    }

    public void setCapacity(int newCapacity) {
        this.capacity = newCapacity;
        if (this.energy > newCapacity) {
            this.energy = newCapacity;
        }
    }

    public int getMaxExtract() {
        return maxExtract;
    }

    public int getMaxReceive() {
        return maxReceive;
    }

    public void consumeEnergyDirect(int amount) {
        energy = Math.max(0, energy - amount);
    }

    @Override
    public void deserializeNBT(Tag nbt) {
        if (!(nbt instanceof CompoundTag compound)) return;

        int savedEnergy = compound.getInt("energy");

        energy = Math.max(0, Math.min(savedEnergy, capacity));
    }
}
