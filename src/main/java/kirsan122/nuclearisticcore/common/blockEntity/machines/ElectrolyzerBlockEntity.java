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

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ElectrolyzerBlockEntity extends CachedRecipeBlockEntity implements MenuProvider, IEnergyUpgrade {
    protected final ContainerData data;
    private final FluidTank[] tanks = new FluidTank[3];
    private final LazyOptional<IFluidHandler>[] handlers = new LazyOptional[3];

    private final ItemStackHandler itemHandler = createTrackedInventory(4, Set.of(), (slot, stack) -> {
        if (slot == 3) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
    });

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.ELECTROLYZER_BE.get(), pos, state, true, true, false, 12000);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 2 -> energyStorage.getEnergyStored();
                    case 3 -> energyStorage.getMaxEnergyStored();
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
        this.tanks[0] = createTrackedTank(12000, true);
        this.tanks[1] = createTrackedOutputTank(12000);
        this.tanks[2] = createTrackedOutputTank(12000);
        handlers[0] =LazyOptional.of(() -> tanks[0]);
        handlers[1] =LazyOptional.of(() -> tanks[1]);
        handlers[2] =LazyOptional.of(() -> tanks[2]);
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

            Optional<ElectrolyzerRecipe> recipeOpt = entity.getCurrentRecipe();

            if (recipeOpt.isPresent()) {
                ElectrolyzerRecipe recipe = recipeOpt.get();

                if (entity.canOutput(recipe.outputFluids()) && entity.energyStorage.getEnergyStored() >= 25) {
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

    }

    private Optional<ElectrolyzerRecipe> getCurrentRecipe() {
        ElectrolyzerRecipe recipe = getCachedRecipe(
                ElectrolyzerRecipe.class,
                List.of(tanks[0].getFluid()),
                () -> {
                    FluidStack input = tanks[0].getFluid();
                    if (input.isEmpty()) return null;
                    return level.getRecipeManager()
                            .getAllRecipesFor(NCRecipes.ELECTROLYZER_TYPE.get())
                            .stream()
                            .filter(r -> r.inputFluid().isFluidEqual(input))
                            .findFirst()
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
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
    }

    @Override
    public boolean isSideConfigurable() {
        return false;
    }

    @Override
    public void refreshCaps() {
        super.refreshCaps();
        for (int i = 0; i < 3; i++) handlers[i].invalidate();
        itemHandlerLazyOptional.invalidate();

        for (int i = 0; i < 3; i++) {
            int finalI = i;
            handlers[i] = LazyOptional.of(() -> tanks[finalI]);
        }
        itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inputTank", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("outputTank1", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("outputTank2", tanks[2].writeToNBT(new CompoundTag()));
        tag.put("inventory", itemHandler.serializeNBT());
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        super.load(tag);
        tanks[0].readFromNBT(tag.getCompound("inputTank"));
        tanks[1].readFromNBT(tag.getCompound("outputTank1"));
        tanks[2].readFromNBT(tag.getCompound("outputTank2"));

        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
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