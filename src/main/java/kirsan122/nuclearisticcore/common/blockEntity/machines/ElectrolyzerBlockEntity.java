package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.energy.DynamicEnergyStorage;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCItems;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.ElectrolyzerMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.ElectrolyzerRecipe;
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

public class ElectrolyzerBlockEntity extends UniversalBlockEntity implements MenuProvider, IEnergyUpgrade {
    private final int maxEnergyStorage = 12000;
    protected final ContainerData data;
    private ElectrolyzerRecipe cachedRecipe = null;
    private FluidStack lastCheckedFluid = FluidStack.EMPTY;
    public boolean inventoryChanged = true;

    private final FluidTank[] tanks = new FluidTank[3];
    private final LazyOptional<IFluidHandler>[] handlers = new LazyOptional[3];

    private final ItemStackHandler itemHandler = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {

            if (slot == 3) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
            else return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();

        }
    };

    @Override
    public boolean isItemInUpgradeHandlerValid(ItemStack stack) {
        return super.isItemInUpgradeHandlerValid(stack) && !stack.is(NCItems.UPGRADE_SPEED.get());
    }

    @Override
    public int getMaxEnergy() {
        return maxEnergyStorage;
    }

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.ELECTROLYZER_BE.get(), pos, state, true, true, false);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 2 -> ElectrolyzerBlockEntity.this.energyStorage.getEnergyStored();
                    case 3 -> ElectrolyzerBlockEntity.this.energyStorage.getMaxEnergyStored();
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
        for (int i = 0; i < 3; i++) {
            final int index = i;
            tanks[i] = new FluidTank(12000) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                    if (level != null && !level.isClientSide) {
                        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                    }
                }
            };
            handlers[i] = LazyOptional.of(() -> tanks[index]);
        }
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


    public LazyOptional<IFluidHandler> getTankCapability(int tankIndex) {
        return handlers[tankIndex];
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.electrolyzer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new ElectrolyzerMenu(containerId, playerInv, this, this.data);
    }


    public static void tick(Level level, BlockPos pos, BlockState state, ElectrolyzerBlockEntity entity) {
        if (level.isClientSide) return;

        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));
        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 3, entity);

        drainItemToTank(entity.tanks[0], entity.itemHandler, 0, 0, entity);
        fillItemFromTank(entity.tanks[1], entity.itemHandler, 1, 1, entity);
        fillItemFromTank(entity.tanks[2], entity.itemHandler, 2, 2, entity);

        if (entity.tanks[0].isEmpty()) {
            return;
        }

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        if (canWork) {

            ElectrolyzerRecipe recipe = entity.getValidatedRecipe(level);

            if (recipe != null && entity.canOutput(recipe.outputFluids()) && entity.energyStorage.getEnergyStored() >= 25) {
                entity.energyStorage.extractEnergy(25, false);


                entity.tanks[0].drain(recipe.inputFluid().getAmount(), IFluidHandler.FluidAction.EXECUTE);
                for (int i = 0; i < 2; i++) {
                    if (!recipe.outputFluids()[i].isEmpty()) {
                        entity.tanks[i + 1].fill(recipe.outputFluids()[i].copy(), IFluidHandler.FluidAction.EXECUTE);
                    }
                }

                setChanged(level, pos, state);
            }
        }

    }

    private ElectrolyzerRecipe getValidatedRecipe(Level level) {
        FluidStack currentFluid = tanks[0].getFluid();


        if (this.inventoryChanged || !currentFluid.isFluidEqual(this.lastCheckedFluid)) {
            this.lastCheckedFluid = currentFluid.copy();
            this.inventoryChanged = false;

            this.cachedRecipe = level.getRecipeManager()
                    .getAllRecipesFor(NCRecipes.ELECTROLYZER_TYPE.get())
                    .stream()
                    .filter(r -> r.inputFluid().isFluidEqual(currentFluid))
                    .findFirst()
                    .orElse(null);
        }


        if (this.cachedRecipe != null && currentFluid.getAmount() >= this.cachedRecipe.inputFluid().getAmount()) {
            return this.cachedRecipe;
        }

        return null;
    }


    private boolean canOutput(FluidStack[] outputs) {
        for (int i = 0; i < 2; i++) {
            if (outputs[i].isEmpty()) continue;
            FluidTank targetTank = tanks[i + 1];
            if (!targetTank.getFluid().isEmpty() && !targetTank.getFluid().isFluidEqual(outputs[i])) return false;
            if (targetTank.getFluidAmount() + outputs[i].getAmount() > targetTank.getCapacity()) return false;
        }
        return true;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        for (int i = 0; i < 3; i++) handlers[i].invalidate();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptional.invalidate();
    }

    @Override
    public boolean isSideConfigurable() {
        return false;
    }

    @Override
    public void refreshCaps() {
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inputTank", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("outputTank1", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("outputTank2", tanks[2].writeToNBT(new CompoundTag()));

        tag.put("energy", energyStorage.serializeNBT());
        tag.put("inventory", itemHandler.serializeNBT());
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tanks[0].readFromNBT(tag.getCompound("inputTank"));
        tanks[1].readFromNBT(tag.getCompound("outputTank1"));
        tanks[2].readFromNBT(tag.getCompound("outputTank2"));

        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));

        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
        inventoryChanged = true;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) {
            return energyStorageLazyOptional.cast();
        }

        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            if (side == null) {
                return LazyOptional.empty();
            }

            Direction blockFacing = this.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
            Direction relativeSide = GuiData.getRelativeSide(blockFacing, side);

            switch (relativeSide) {
                case SOUTH -> {

                    return handlers[0].cast();
                }
                case WEST -> {

                    return handlers[1].cast();
                }
                case EAST -> {

                    return handlers[2].cast();
                }
                default -> {

                    return LazyOptional.empty();
                }
            }
        }

        return super.getCapability(cap, side);
    }
}