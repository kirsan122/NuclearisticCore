package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.energy.DynamicEnergyStorage;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.FluidCoolerMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.FluidCoolerRecipe;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class FluidCoolerBlockEntity extends CachedRecipeBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 100;

    private final FluidTank[] tanks = new FluidTank[2];
    private final LazyOptional<IFluidHandler>[] handlers = new LazyOptional[2];

    private final ItemStackHandler itemHandler = createTrackedInventory(5, Set.of(), (slot, stack) -> {
        if (slot == 4) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
    });

    public FluidCoolerBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.FLUID_COOLER_BE.get(), pos, state, true, true, true, 16000);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(FluidCoolerBlockEntity.this);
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
        this.tanks[0] = createTrackedTank(12000, true);
        this.tanks[1] = createTrackedOutputTank(12000);
        this.handlers[0] = LazyOptional.of(() -> this.tanks[0]);
        this.handlers[1] = LazyOptional.of(() -> this.tanks[1]);
    }

    @Override
    public int getBaseProcessTime() {
        return this.maxProgress;
    }

    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);

    public LazyOptional<IFluidHandler> getTankCapability(int tankIndex) {
        return handlers[tankIndex];
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.fluid_cooler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new FluidCoolerMenu(containerId, playerInv, this, this.data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FluidCoolerBlockEntity entity) {
        if (level.isClientSide) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 4, entity);

        drainItemToTank(entity.tanks[0], entity.itemHandler, 0, 1, entity);
        fillItemFromTank(entity.tanks[1], entity.itemHandler, 2, 3, entity);

        var inputTank = entity.tanks[0];
        if (inputTank.isEmpty()) {
            if (entity.progress > 0) {
                entity.progress = 0;
                setChanged(level, pos, state);
            }
            return;
        }

        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        if (canWork) {
            Optional<FluidCoolerRecipe> recipeOpt = entity.getCurrentRecipe();

            if (recipeOpt.isPresent()) {
                FluidCoolerRecipe recipe = recipeOpt.get();
                int currentEnergyConsumption = SpeedUpgradeItem.getEnergyUsage(35, entity.getUpgradeSlots());

                if (entity.canOutput(recipe.outputFluid()) && entity.energyStorage.getEnergyStored() >= currentEnergyConsumption) {
                    entity.energyStorage.extractEnergy(currentEnergyConsumption, false);
                    entity.progress++;

                    int currentMaxProgress = SpeedUpgradeItem.getCookTime(entity);


                    if (entity.progress >= currentMaxProgress) {
                        inputTank.drain(recipe.inputFluid().getAmount(), IFluidHandler.FluidAction.EXECUTE);

                        if (!recipe.outputFluid().isEmpty()) {
                            entity.tanks[1].fill(recipe.outputFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
                        }

                        entity.progress = 0;

                    }
                    setChanged(level, pos, state);
                } else {

                    if (entity.progress > 0) {
                        entity.progress--;
                        setChanged(level, pos, state);
                    }
                }
            }
        }
    }

    private Optional<FluidCoolerRecipe> getCurrentRecipe() {
        FluidCoolerRecipe recipe = getCachedRecipe(
                FluidCoolerRecipe.class,
                List.of(tanks[0].getFluid()),
                () -> {
                    FluidStack input = tanks[0].getFluid();
                    if (input.isEmpty()) return null;
                    return level.getRecipeManager()
                            .getAllRecipesFor(NCRecipes.FLUID_COOLER_TYPE.get())
                            .stream()
                            .filter(r -> r.inputFluid().isFluidEqual(input))
                            .findFirst()
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }

    private boolean canOutput(FluidStack output) {

        if (output.isEmpty()) return true;
        FluidTank targetTank = tanks[1];
        if (!targetTank.getFluid().isEmpty() && !targetTank.getFluid().isFluidEqual(output)) return false;
        if (targetTank.getFluidAmount() + output.getAmount() > targetTank.getCapacity()) return false;

        return true;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        for (int i = 0; i < 2; i++) handlers[i].invalidate();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptional.invalidate();
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inputTank", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("outputTank", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        super.load(tag);
        tanks[0].readFromNBT(tag.getCompound("inputTank"));
        tanks[1].readFromNBT(tag.getCompound("outputTank"));
        progress = tag.getInt("progress");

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
                return LazyOptional.empty();
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 0) return LazyOptional.empty();
            switch (sideMode) {
                case 1 -> {
                    return handlers[0].cast();
                }
                case 2 -> {
                    return handlers[1].cast();
                }
            }
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void refreshCaps() {
        super.refreshCaps();
        itemHandlerLazyOptional.invalidate();
        handlers[0].invalidate();
        handlers[1].invalidate();

        itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        handlers[0] = LazyOptional.of(() -> tanks[0]);
        handlers[1] = LazyOptional.of(() -> tanks[1]);
    }
}
