package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.block.machines.AirCollectorBlock;
import kirsan122.nuclearisticcore.common.energy.DynamicEnergyStorage;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCFluids;
import kirsan122.nuclearisticcore.common.init.NCItems;
import kirsan122.nuclearisticcore.common.inventory.AirCollectorMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AirCollectorBlockEntity extends UniversalBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    private final int maxEnergyStorage = 16000;
    protected final ContainerData data;

    private final FluidTank tank = new FluidTank(8000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    };
    private LazyOptional<IFluidHandler> handler = LazyOptional.of(() -> tank);

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot < 2) return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
            return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        }
    };

    public AirCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.AIR_COLLECTOR_BE.get(), pos, state, true, true, true);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 2 -> AirCollectorBlockEntity.this.energyStorage.getEnergyStored();
                    case 3 -> AirCollectorBlockEntity.this.energyStorage.getMaxEnergyStored();
                    default -> 2;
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

    @Override
    public int getBaseProcessTime() {
        return 1;
    }

    private final DynamicEnergyStorage energyStorage = new DynamicEnergyStorage(maxEnergyStorage, 1000, 1000) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {

            int received = super.receiveEnergy(maxReceive, simulate);
            if (received > 0 && !simulate) {
                setChanged();
            }
            return received;
        }
    };


    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
    private LazyOptional<IEnergyStorage> energyStorageLazyOptional = LazyOptional.of(() -> createEnergyStorageWrapper(this.energyStorage));


    public LazyOptional<IFluidHandler> getTankCapability() {
        return handler;
    }

    public LazyOptional<IFluidHandler> getTankCapability(int tankIndex) {
        return handler;
    }

    @Override
    public int getMaxEnergy() {
        return maxEnergyStorage;
    }

    @Override
    public boolean isItemInUpgradeHandlerValid(ItemStack stack) {
        return super.isItemInUpgradeHandlerValid(stack) && !stack.is(NCItems.UPGRADE_SPEED.get());
    }

    @Override
    public void refreshCaps() {
        this.itemHandlerLazyOptional.invalidate();
        this.energyStorageLazyOptional.invalidate();
        this.handler.invalidate();

        this.itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        this.energyStorageLazyOptional = LazyOptional.of(() -> createEnergyStorageWrapper(this.energyStorage));
        this.handler = LazyOptional.of(() -> tank);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.air_collector");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new AirCollectorMenu(containerId, playerInv, this, this.data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AirCollectorBlockEntity entity) {
        if (level.isClientSide()) return;

        boolean isActive = false;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 2, entity);

        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));

        fillItemFromTank(entity.tank, entity.itemHandler, 0, 1, entity);

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        if (canWork) {
            if (entity.energyStorage.getEnergyStored() >= 30) {

                FluidStack stack = new FluidStack(NCFluids.AIR.getSource(), 5);

                if (entity.canOutput(stack)) {
                    isActive = true;

                    entity.energyStorage.extractEnergy(30, false);

                    entity.tank.fill(stack, IFluidHandler.FluidAction.EXECUTE);

                    entity.setChanged();
                }
            }
        }
        if (state.getValue(AirCollectorBlock.ACTIVE) != isActive) {
            level.setBlock(pos, state.setValue(AirCollectorBlock.ACTIVE, isActive), 3);
        }

    }

    private boolean canOutput(FluidStack output) {
        if (output.isEmpty()) return true;
        FluidTank targetTank = tank;
        if (!targetTank.getFluid().isEmpty() && !targetTank.getFluid().isFluidEqual(output)) return false;
        if (targetTank.getFluidAmount() + output.getAmount() > targetTank.getCapacity()) return false;

        return true;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        handler.invalidate();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptional.invalidate();
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("Tank", tank.writeToNBT(new CompoundTag()));
        tag.put("energy", energyStorage.serializeNBT());
        tag.put("inventory", itemHandler.serializeNBT());
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("Tank"));

        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        Direction blockFacing = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction relativeSide = GuiData.getRelativeSide(blockFacing, side);

        if (cap == ForgeCapabilities.ENERGY) {
            if (side == null) {
                return energyStorageLazyOptional.cast();
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode != 1) return LazyOptional.empty();

            return energyStorageLazyOptional.cast();
        }

        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            if (side == null) {
                return handler.cast();
            }

            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);
            if (sideMode != 2) return LazyOptional.empty();

        }

        return super.getCapability(cap, side);
    }
}