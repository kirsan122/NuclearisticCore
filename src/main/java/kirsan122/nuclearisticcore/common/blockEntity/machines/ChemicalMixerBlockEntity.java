package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.ChemicalMixerMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.ChemicalMixingRecipe;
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

public class ChemicalMixerBlockEntity extends CachedRecipeBlockEntity<ChemicalMixingRecipe> implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 140;

    private final FluidTank[] tanks = new FluidTank[3];
    private final LazyOptional<IFluidHandler>[] handlers = new LazyOptional[3];

    private final ItemStackHandler itemHandler = createTrackedInventory(6, Set.of(3), (slot, stack) -> {
        if (slot == 5) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        if (slot < 3) return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
        return true;
    });

    public ChemicalMixerBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.CHEMICAL_MIXER_BE.get(), pos, state, true, true, true, 12000);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(ChemicalMixerBlockEntity.this);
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
        this.tanks[1] = createTrackedTank(12000, true);
        this.tanks[2] = createTrackedOutputTank(12000);
        this.handlers[0] = LazyOptional.of(() -> this.tanks[0]);
        this.handlers[1] = LazyOptional.of(() -> this.tanks[1]);
        this.handlers[2] = LazyOptional.of(() -> this.tanks[2]);
    }

    @Override
    public int getBaseProcessTime() {
        return maxProgress;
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
        return Component.translatable("block.nuclearisticcore.chemical_mixer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new ChemicalMixerMenu(containerId, playerInv, this, this.data);
    }

    @Override
    protected @Nullable Integer progress() {
        return progress;
    }

    @Override
    protected void setProgress(int value) {
        progress = value;
    }

    private boolean matchesFluidsByType(ChemicalMixingRecipe recipe, FluidStack tank0, FluidStack tank1) {
        FluidStack req0 = recipe.inputFluids()[0];
        FluidStack req1 = recipe.inputFluids()[1];

        boolean directMatch = isSameFluidType(tank0, req0) && isSameFluidType(tank1, req1);
        boolean swappedMatch = isSameFluidType(tank0, req1) && isSameFluidType(tank1, req0);

        return directMatch || swappedMatch;
    }

    private boolean isSameFluidType(FluidStack inTank, FluidStack required) {
        if (required.isEmpty()) return inTank.isEmpty();
        return inTank.isFluidEqual(required);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ChemicalMixerBlockEntity entity) {
        entity.tick(40, SpeedUpgradeItem.getCookTime(entity), entity.tanks[0], level, pos, state, () -> {
            chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 5, entity);

            drainItemToTank(entity.tanks[0], entity.itemHandler, 0, 0, entity);
            drainItemToTank(entity.tanks[1], entity.itemHandler, 1, 1, entity);
            fillItemFromTank(entity.tanks[2], entity.itemHandler, 2, 2, entity);
        });
    }

    @Override
    protected Optional<ChemicalMixingRecipe> getCurrentRecipe() {
        ChemicalMixingRecipe recipe = getCachedRecipe(
                ChemicalMixingRecipe.class,
                List.of(tanks[0].getFluid(), tanks[1].getFluid(), itemHandler.getStackInSlot(3)),
                () -> {
                    FluidStack f1 = tanks[0].getFluid();
                    FluidStack f2 = tanks[1].getFluid();
                    ItemStack itemIn = itemHandler.getStackInSlot(3);

                    return level.getRecipeManager()
                            .getAllRecipesFor(NCRecipes.CHEMICAL_MIXING.get())
                            .stream()
                            .filter(r -> matchesFluidsByType(r, f1, f2) && r.ingredient().test(itemIn))
                            .findFirst()
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }

    @Override
    protected void craft(ChemicalMixingRecipe recipe) {
        if (!recipe.inputFluids()[0].isEmpty()) {
            tanks[0].drain(recipe.inputFluids()[0].getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (!recipe.inputFluids()[1].isEmpty()) {
            tanks[1].drain(recipe.inputFluids()[1].getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (recipe.ingredient() != null && !recipe.ingredient().ingredient().isEmpty()) {
            itemHandler.extractItem(3, recipe.ingredient().count(), false);
        }

        if (!recipe.outputFluid().isEmpty()) {
            tanks[2].fill(recipe.outputFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (!recipe.resultItem().isEmpty()) {
            itemHandler.insertItem(4, recipe.resultItem().copy(), false);
        }
    }

    @Override
    protected boolean canOutput(ChemicalMixingRecipe recipe) {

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
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inputTank1", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("inputTank2", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("outputTank", tanks[2].writeToNBT(new CompoundTag()));
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        super.load(tag);
        tanks[0].readFromNBT(tag.getCompound("inputTank1"));
        tanks[1].readFromNBT(tag.getCompound("inputTank2"));
        tanks[2].readFromNBT(tag.getCompound("outputTank"));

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
                if (relativeSide == Direction.WEST) return handlers[0].cast();
                if (relativeSide == Direction.EAST) return handlers[1].cast();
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
        super.refreshCaps();
        itemHandlerLazyOptional.invalidate();
        handlers[0].invalidate();
        handlers[1].invalidate();
        handlers[2].invalidate();

        itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        handlers[0] = LazyOptional.of(() -> tanks[0]);
        handlers[1] = LazyOptional.of(() -> tanks[1]);
        handlers[2] = LazyOptional.of(() -> tanks[2]);
    }
}