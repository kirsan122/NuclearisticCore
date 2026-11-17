package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.energy.DynamicEnergyStorage;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.ChemicalMixerMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.ChemicalMixerRecipe;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ChemicalMixerBlockEntity extends UniversalBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    private final int maxEnergyStorage = 12000;
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 140;
    public boolean inventoryChanged = true;
    private ChemicalMixerRecipe cachedRecipe = null;

    private Fluid lastCheckedFluid1 = Fluids.EMPTY;
    private int lastCheckedAmount1 = 0;
    private Fluid lastCheckedFluid2 = Fluids.EMPTY;
    private int lastCheckedAmount2 = 0;


    private final FluidTank[] tanks = new FluidTank[3];
    private final LazyOptional<IFluidHandler>[] handlers = new LazyOptional[3];

    private final ItemStackHandler itemHandler = new ItemStackHandler(6) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (slot == 3) {
                inventoryChanged = true;
            }
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {

            if (slot == 5) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
            if (slot < 3) return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();

            return super.isItemValid(slot, stack);
        }
    };

    public ChemicalMixerBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.CHEMICAL_MIXER_BE.get(), pos, state, true, true, true);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> ChemicalMixerBlockEntity.this.progress;
                    case 1 -> ChemicalMixerBlockEntity.this.maxProgress;
                    case 2 -> ChemicalMixerBlockEntity.this.energyStorage.getEnergyStored();
                    case 3 -> ChemicalMixerBlockEntity.this.energyStorage.getMaxEnergyStored();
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
        for (int i = 0; i < 3; i++) {
            this.tanks[i] = new FluidTank(12000) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                    if (level != null && !level.isClientSide) {
                        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                    }
                }
            };
        }
        this.handlers[0] = LazyOptional.of(() -> this.tanks[0]);
        this.handlers[1] = LazyOptional.of(() -> this.tanks[1]);
        this.handlers[2] = LazyOptional.of(() -> this.tanks[2]);
    }

    @Override
    public int getBaseProcessTime() {
        return this.maxProgress;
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
        return Component.translatable("block.nuclearisticcore.chemical_mixer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new ChemicalMixerMenu(containerId, playerInv, this, this.data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ChemicalMixerBlockEntity entity) {
        if (level.isClientSide) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 5, entity);

        drainItemToTank(entity.tanks[0], entity.itemHandler, 0, 0, entity);
        drainItemToTank(entity.tanks[1], entity.itemHandler, 1, 1, entity);
        fillItemFromTank(entity.tanks[2], entity.itemHandler, 2, 2, entity);

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        if (canWork) {
            ChemicalMixerRecipe recipe = entity.getCurrentRecipe();


            if (recipe == null || !entity.canOutput(recipe)) {
                if (entity.progress > 0) {
                    entity.progress = 0;
                    setChanged(level, pos, state);
                }
                return;
            }


            int energyUsage = 40;


            if (entity.energyStorage.getEnergyStored() >= energyUsage) {
                entity.energyStorage.extractEnergy(energyUsage, false);
                entity.progress++;


                if (entity.progress >= entity.maxProgress) {
                    entity.craft(recipe);

                    entity.progress = 0;
                    entity.inventoryChanged = true;
                }
                setChanged(level, pos, state);
            }
        }
    }

    private ChemicalMixerRecipe getCurrentRecipe() {
        assert level != null;

        FluidStack fluid1 = tanks[0].getFluid();
        FluidStack fluid2 = tanks[1].getFluid();

        if (this.inventoryChanged
                || fluid1.getFluid() != this.lastCheckedFluid1
                || fluid1.getAmount() < this.lastCheckedAmount1
                || fluid2.getFluid() != this.lastCheckedFluid2
                || fluid2.getAmount() < this.lastCheckedAmount2
        ) {
            this.lastCheckedFluid1 = fluid1.getFluid();
            this.lastCheckedAmount1 = fluid1.getAmount();
            this.lastCheckedFluid2 = fluid2.getFluid();
            this.lastCheckedAmount2 = fluid2.getAmount();
            this.inventoryChanged = false;

            this.cachedRecipe = level.getRecipeManager()
                    .getAllRecipesFor(NCRecipes.CHEMICAL_MIXER_TYPE.get())
                    .stream()
                    .filter(r -> {

                        FluidStack reqFluid1 = r.inputFluids()[0];
                        if (reqFluid1.isEmpty()) {

                            if (!fluid1.isEmpty()) return false;
                        } else {

                            if (!reqFluid1.isFluidEqual(fluid1) || fluid1.getAmount() < reqFluid1.getAmount())
                                return false;
                        }


                        FluidStack reqFluid2 = r.inputFluids()[1];
                        if (reqFluid2.isEmpty()) {

                            if (!fluid2.isEmpty()) return false;
                        } else {
                            if (!reqFluid2.isFluidEqual(fluid2) || fluid2.getAmount() < reqFluid2.getAmount())
                                return false;
                        }


                        var sizedIng = r.ingredient();
                        if (sizedIng == null || sizedIng.getIngredient().isEmpty()) {
                        } else {
                            ItemStack itemInSlot = itemHandler.getStackInSlot(3);

                            return sizedIng.test(itemInSlot) && itemInSlot.getCount() >= sizedIng.getCount();
                        }

                        return true;
                    })
                    .findFirst()
                    .orElse(null);
        }

        return this.cachedRecipe;
    }

    private void craft(ChemicalMixerRecipe recipe) {
        if (!recipe.inputFluids()[0].isEmpty()) {
            tanks[0].drain(recipe.inputFluids()[0].getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (!recipe.inputFluids()[1].isEmpty()) {
            tanks[1].drain(recipe.inputFluids()[1].getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (recipe.ingredient() != null && !recipe.ingredient().getIngredient().isEmpty()) {
            itemHandler.extractItem(3, recipe.ingredient().getCount(), false);
        }

        if (!recipe.outputFluid().isEmpty()) {
            tanks[2].fill(recipe.outputFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (!recipe.resultItem().isEmpty()) {
            itemHandler.insertItem(4, recipe.resultItem().copy(), false);
        }
    }

    private boolean canOutput(ChemicalMixerRecipe recipe) {

        FluidStack outputFluid = recipe.outputFluid();
        if (!outputFluid.isEmpty()) {
            var outTank = tanks[2];

            if (!outTank.isEmpty() && !outTank.getFluid().isFluidEqual(outputFluid)) return false;

            if (outTank.getFluidAmount() + outputFluid.getAmount() > outTank.getCapacity()) return false;
        }


        ItemStack recipeResultItem = recipe.resultItem();
        if (!recipeResultItem.isEmpty()) {
            ItemStack slotOut = itemHandler.getStackInSlot(4);
            if (!slotOut.isEmpty()) {

                if (!ItemStack.isSameItemSameTags(slotOut, recipeResultItem)) return false;

                return slotOut.getCount() + recipeResultItem.getCount() <= slotOut.getMaxStackSize();
            }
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
    public int getMaxEnergy() {
        return maxEnergyStorage;
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inputTank1", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("inputTank2", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("outputTank", tanks[2].writeToNBT(new CompoundTag()));
        tag.put("energy", energyStorage.serializeNBT());
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tanks[0].readFromNBT(tag.getCompound("inputTank1"));
        tanks[1].readFromNBT(tag.getCompound("inputTank2"));
        tanks[2].readFromNBT(tag.getCompound("outputTank"));

        progress = tag.getInt("progress");

        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));

        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }

        this.inventoryChanged = true;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        Direction blockFacing = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction relativeSide = GuiData.getRelativeSide(blockFacing, side);

        if (cap == ForgeCapabilities.ENERGY) {
            if (side != null) {
                int sideId = relativeSide.get3DDataValue();
                int sideMode = getDeviceSideMode(sideId);
                if (sideMode != 1) return LazyOptional.empty();
            }
            return energyStorageLazyOptional.cast();
        }

        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            if (side == null) {
                return LazyOptional.empty();
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 0) return LazyOptional.empty();

            if (sideMode == 2) return handlers[2].cast();

            if (sideMode == 1) {
                if (side == Direction.WEST) return handlers[0].cast();
                if (side == Direction.EAST) return handlers[1].cast();
            }
        }

        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == null) {
                return itemHandlerLazyOptional.cast();
            }

            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 0) return LazyOptional.empty();

            if (sideMode == 1) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 0, 1)).cast();
            }

            if (sideMode == 2) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 2, 4) {
                    @Override
                    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                        return stack;
                    }
                }).cast();
            }

            return LazyOptional.of(() -> new RangedWrapper(itemHandler, 1, 2)).cast();
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void refreshCaps() {
        this.itemHandlerLazyOptional.invalidate();
        this.energyStorageLazyOptional.invalidate();
        this.handlers[0].invalidate();
        this.handlers[1].invalidate();
        this.handlers[2].invalidate();

        this.itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        this.energyStorageLazyOptional = LazyOptional.of(() -> createEnergyStorageWrapper(this.energyStorage));
        this.handlers[0] = LazyOptional.of(() -> tanks[0]);
        this.handlers[1] = LazyOptional.of(() -> tanks[1]);
        this.handlers[2] = LazyOptional.of(() -> tanks[2]);
    }
}