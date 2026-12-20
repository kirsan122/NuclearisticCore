package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.energy.DynamicEnergyStorage;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.block.machines.EnergyStorageBlock;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.inventory.EnergyStorageMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Created by kirsan122,
 * Data: 17.12.2026,
 * Time: 12:49
 */
public class EnergyStorageBlockEntity extends UniversalBlockEntity implements MenuProvider {
    protected final ContainerData data;

    private final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        }
    };
    private final DynamicEnergyStorage energyStorage;

    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
    private LazyOptional<IEnergyStorage> energyStorageLazyOptionalExtract;
    private LazyOptional<IEnergyStorage> energyStorageLazyOptionalReceive;

    public EnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.ENERGY_STORAGE_BE.get(), pos, state, false, false, true, 0);

        int capacity = 0;
        int maxTransfer = 0;
        if (state.getBlock() instanceof EnergyStorageBlock block) {
            capacity = block.getCapacity();
            maxTransfer = block.getMaxTransfer();
        }
        this.energyStorage = new DynamicEnergyStorage(capacity, maxTransfer) {
            @Override
            public int receiveEnergy(int maxReceive, boolean simulate) {
                int received = super.receiveEnergy(maxReceive, simulate);
                if (received > 0 && !simulate) {
                    setChanged();
                }
                return received;
            }

            @Override
            public int extractEnergy(int maxExtract, boolean simulate) {
                int extracted = super.extractEnergy(maxExtract, simulate);
                if (extracted > 0 && !simulate) {
                    setChanged();
                }
                return extracted;
            }
        };
        this.energyStorageLazyOptionalExtract = LazyOptional.of(() -> createEnergyStorageWrapper(energyStorage, false));
        this.energyStorageLazyOptionalReceive = LazyOptional.of(() -> createEnergyStorageWrapper(energyStorage, true));
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 2 -> energyStorage.getEnergyStored();
                    case 3 -> energyStorage.getMaxEnergyStored();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
    }

    // mode = true => can receive if mode = false => can extract
    protected IEnergyStorage createEnergyStorageWrapper(EnergyStorage energyStorage, boolean mode) {
        return new IEnergyStorage() {
            @Override
            public int receiveEnergy(int maxReceive, boolean simulate) {
                if (!mode) return 0;
                return energyStorage.receiveEnergy(maxReceive, simulate);
            }

            @Override
            public int extractEnergy(int maxExtract, boolean simulate) {
                if (mode) return 0;
                return energyStorage.extractEnergy(maxExtract, simulate);
            }

            @Override
            public int getEnergyStored() {
                return energyStorage.getEnergyStored();
            }

            @Override
            public int getMaxEnergyStored() {
                return energyStorage.getMaxEnergyStored();
            }

            @Override
            public boolean canExtract() {
                return !mode;
            }

            @Override
            public boolean canReceive() {
                return mode;
            }
        };
    }



    public static void tick(Level level, EnergyStorageBlockEntity entity) {
        if (level.isClientSide) return;

        chargeStorageFromSlot(entity.energyStorage, entity.itemHandler, 0, entity.energyStorage.getMaxExtract(), entity);
        dischargeStorageToSlot(entity.energyStorage, entity.itemHandler, 1, entity.energyStorage.getMaxExtract(), entity);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.energy_storage");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new EnergyStorageMenu(id, inventory, this, data);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inventory", itemHandler.serializeNBT());
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptionalExtract.invalidate();
        energyStorageLazyOptionalReceive.invalidate();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull net.minecraftforge.common.capabilities.Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        Direction blockFacing = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction relativeSide = GuiData.getRelativeSide(blockFacing, side);

        if (cap == ForgeCapabilities.ENERGY) {
            if (side == null) {
                return super.getCapability(cap, null);
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 1) return energyStorageLazyOptionalReceive.cast();
            if (sideMode == 2) return energyStorageLazyOptionalExtract.cast();

            return LazyOptional.empty();
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void refreshCaps() {
        super.refreshCaps();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptionalExtract.invalidate();
        energyStorageLazyOptionalReceive.invalidate();

        itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        energyStorageLazyOptionalExtract = LazyOptional.of(() -> createEnergyStorageWrapper(energyStorage, false));
        energyStorageLazyOptionalReceive = LazyOptional.of(() -> createEnergyStorageWrapper(energyStorage, true));
    }
}
