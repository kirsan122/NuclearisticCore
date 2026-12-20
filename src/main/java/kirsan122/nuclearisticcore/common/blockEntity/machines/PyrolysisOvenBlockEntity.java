package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.PyrolysisOvenMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.FluidPyrolysisRecipe;
import kirsan122.nuclearisticcore.common.recipe.SolidPyrolysisRecipe;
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
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Created by kirsan122,
 * Data: 04.11.2026,
 * Time: 10:28
 */
public class PyrolysisOvenBlockEntity extends CachedRecipeBlockEntity<FluidPyrolysisRecipe> implements MenuProvider, IEnergyUpgrade {
    private int fluidProgress = 0;
    private int solidProgress = 0;
    private int maxProgress = 200;
    private int currentMode = 0;
    protected final ContainerData data;
    private final int energyPerTick = 40;

    private final FluidTank[] tanks = new FluidTank[3];

    private final ItemStackHandler itemHandler = createTrackedInventory(7, Set.of(4), (slot, stack) -> {
        if (slot == 6) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        if (slot < 4) return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
        return true;
    });

    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
    private LazyOptional<IFluidHandler>[] handlers = new LazyOptional[3];

    public PyrolysisOvenBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.PYROLYSIS_OVEN_BE.get(), pos, state, true, true, true, 22000);

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> fluidProgress;
                    case 1 -> maxProgress;
                    case 2 -> energyStorage.getEnergyStored();
                    case 3 -> energyStorage.getMaxEnergyStored();
                    case 4 -> currentMode;
                    case 5 -> solidProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 6;
            }
        };
        this.tanks[0] = createTrackedTank(8000, 0);
        this.tanks[1] = createTrackedTank(8000, -1);
        this.tanks[2] = createTrackedTank(8000, 1);
        this.handlers[0] = LazyOptional.of(() -> this.tanks[0]);
        this.handlers[1] = LazyOptional.of(() -> this.tanks[1]);
        this.handlers[2] = LazyOptional.of(() -> this.tanks[2]);
    }

    public void toggleMode() {
        currentMode = currentMode == 0 ? 1 : 0;
    }

    public int getCurrentMode() {
        return currentMode;
    }

    public LazyOptional<IFluidHandler> getTankCapability(int tankIndex) {
        return handlers[tankIndex];
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    protected void onInputSlotChanged(int slot) {
        if (slot == 4) {
            markRecipeDirty(1);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.pyrolysis_oven");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new PyrolysisOvenMenu(containerId, playerInv, this, this.data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PyrolysisOvenBlockEntity entity) {
        if (level.isClientSide) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 6, entity);
        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }

        if (!canWork) {
            entity.decayFluidProgress();
            entity.decaySolidProgress();
            return;
        }

        entity.tickFluidMode(level, pos, state);
        entity.tickSolidMode(level, pos, state);
    }

    private void decayFluidProgress() {
        if (this.fluidProgress > 0) {
            this.fluidProgress--;
            setChanged();
        }
    }

    private void decaySolidProgress() {
        if (this.solidProgress > 0) {
            this.solidProgress--;
            setChanged();
        }
    }

    private void tickFluidMode(Level level, BlockPos pos, BlockState state) {
        FluidTank inputTank = tanks[0];
        FluidTank outputTank = tanks[1];

        if (inputTank.isEmpty()) {
            decayFluidProgress();
            return;
        }

        FluidPyrolysisRecipe recipe = getCachedRecipe(
                0,
                FluidPyrolysisRecipe.class,
                List.of(tanks[0].getFluid()),
                () -> {
                    FluidStack input = this.tanks[0].getFluid();
                    if (input.isEmpty()) return null;
                    return this.level.getRecipeManager()
                            .getAllRecipesFor(NCRecipes.FLUID_PYROLYSIS.get())
                            .stream()
                            .filter(r -> r.input().isFluidEqual(input))
                            .findFirst()
                            .orElse(null);
                }
        );

        if (recipe != null && canOutputFluid(recipe.output(), outputTank)) {

            if (this.energyStorage.getEnergyStored() >= energyPerTick) {

                this.energyStorage.extractEnergy(energyPerTick, false);
                this.fluidProgress++;

                if (this.fluidProgress >= maxProgress) {
                    inputTank.drain(recipe.input().getAmount(), IFluidHandler.FluidAction.EXECUTE);
                    outputTank.fill(recipe.output().copy(), IFluidHandler.FluidAction.EXECUTE);
                    this.fluidProgress = 0;
                }
                setChanged(level, pos, state);
            }
        } else {
            if (this.fluidProgress > 0) {
                this.fluidProgress--;
                setChanged(level, pos, state);
            }
        }
    }

    private void tickSolidMode(Level level, BlockPos pos, BlockState state) {

        ItemStack inputStack = itemHandler.getStackInSlot(4);
        FluidTank inputFluidTank = tanks[2];
        if (inputStack.isEmpty() || inputFluidTank.isEmpty()) {
            decaySolidProgress();
            return;
        }

        SolidPyrolysisRecipe recipe = getCachedRecipe(
                1,
                SolidPyrolysisRecipe.class,
                List.of(itemHandler.getStackInSlot(4), tanks[2].getFluid()),
                () -> {
                    ItemStack stack = itemHandler.getStackInSlot(4);
                    FluidStack fluid = tanks[2].getFluid();
                    if (stack.isEmpty() || fluid.isEmpty()) return null;
                    return this.level.getRecipeManager()
                            .getAllRecipesFor(NCRecipes.SOLID_PYROLYSIS.get())
                            .stream()
                            .filter(r -> r.ingredient().test(stack) && r.inputFluid().isFluidEqual(fluid))
                            .findFirst()
                            .orElse(null);
                }
        );
        if (recipe != null && canOutputItemStack(recipe.result())) {

            if (this.energyStorage.getEnergyStored() >= energyPerTick) {
                this.energyStorage.extractEnergy(energyPerTick, false);
                this.solidProgress++;

                if (this.solidProgress >= maxProgress) {
                    itemHandler.extractItem(4, recipe.ingredient().count(), false);
                    inputFluidTank.drain(recipe.inputFluid().getAmount(), IFluidHandler.FluidAction.EXECUTE);

                    itemHandler.insertItem(5, recipe.result().copy(), false);
                    this.solidProgress = 0;
                }
                setChanged(level, pos, state);
            }
        } else {
            if (this.solidProgress > 0) {
                this.solidProgress--;
                setChanged(level, pos, state);
            }
        }
    }

    private boolean canOutputFluid(FluidStack recipeOutput, FluidTank targetTank) {
        if (recipeOutput.isEmpty()) return true;
        if (!targetTank.getFluid().isEmpty() && !targetTank.getFluid().isFluidEqual(recipeOutput)) return false;
        return targetTank.getFluidAmount() + recipeOutput.getAmount() <= targetTank.getCapacity();
    }

    private boolean canOutputItemStack(ItemStack recipeOutput) {
        ItemStack currentOutput = itemHandler.getStackInSlot(5);
        if (currentOutput.isEmpty()) return true;
        if (!ItemStack.isSameItemSameTags(currentOutput, recipeOutput)) return false;
        return currentOutput.getCount() + recipeOutput.getCount() <= currentOutput.getMaxStackSize();
    }

    @Override
    protected Optional<FluidPyrolysisRecipe> getCurrentRecipe() {
        return Optional.empty();
    }

    @Override
    protected boolean canOutput(FluidPyrolysisRecipe recipe) {
        return false;
    }

    @Override
    protected void craft(FluidPyrolysisRecipe recipe) {
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        for (int i = 0; i < tanks.length; i++) handlers[i].invalidate();
        itemHandlerLazyOptional.invalidate();
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.putInt("fluidProgress", fluidProgress);
        tag.putInt("solidProgress", solidProgress);
        tag.put("inputTank", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("outputTank", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("inputTank2", tanks[2].writeToNBT(new CompoundTag()));
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("mode", currentMode);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        super.load(tag);
        fluidProgress = tag.getInt("fluidProgress");
        solidProgress = tag.getInt("solidProgress");
        tanks[0].readFromNBT(tag.getCompound("inputTank"));
        tanks[1].readFromNBT(tag.getCompound("outputTank"));
        tanks[2].readFromNBT(tag.getCompound("inputTank2"));

        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
        currentMode = tag.getInt("mode");
    }

    @Override
    public void refreshCaps() {
        super.refreshCaps();
        itemHandlerLazyOptional.invalidate();
        for (int i = 0; i < tanks.length; i++) handlers[i].invalidate();

        if (currentMode == 0) {

            itemHandlerLazyOptional = LazyOptional.empty();

            handlers[0] = LazyOptional.of(() -> tanks[0]);
            handlers[1] = LazyOptional.of(() -> tanks[1]);
            handlers[2] = LazyOptional.empty();
        } else {

            itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);

            handlers[0] = LazyOptional.empty();
            handlers[1] = LazyOptional.empty();
            handlers[2] = LazyOptional.of(() -> tanks[2]);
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
                return LazyOptional.empty();
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (currentMode == 0) {
                switch (sideMode) {
                    case 1 -> {
                        return handlers[0].cast();
                    }
                    case 2 -> {
                        return handlers[1].cast();
                    }
                }
            }

            if (currentMode == 1 && sideMode == 1) {
                return handlers[2].cast();
            }
            return LazyOptional.empty();
        }

        if (cap == ForgeCapabilities.ITEM_HANDLER && currentMode == 1) {
            if (side == null) {
                return itemHandlerLazyOptional.cast();
            }

            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 1) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 4, 5)).cast();
            }

            if (sideMode == 2) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 5, 6) {
                    @Override
                    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                        return stack;
                    }
                }).cast();
            }
            return LazyOptional.empty();

        }

        return super.getCapability(cap, side);
    }
}
