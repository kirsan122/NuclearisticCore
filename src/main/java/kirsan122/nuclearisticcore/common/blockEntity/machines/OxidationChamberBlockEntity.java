package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.ChemicalMixerMenu;
import kirsan122.nuclearisticcore.common.inventory.OxidationChamberMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.ChemicalMixerRecipe;
import kirsan122.nuclearisticcore.common.recipe.OxidationChamberRecipe;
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
 * Data: 30.11.2026,
 * Time: 18:04
 */
public class OxidationChamberBlockEntity extends CachedRecipeBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 200;

    private final FluidTank tank = createTrackedTank(12000, true);
    private LazyOptional<IFluidHandler> handler = LazyOptional.of(() -> tank);;

    private final ItemStackHandler itemHandler = createTrackedInventory(5, Set.of(0), (slot, stack) -> {
        if (slot == 4) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        if (slot == 2 || slot == 3) return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
        return true;
    });

    public OxidationChamberBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.OXIDATION_CHAMBER_BE.get(), pos, state, true, true, true, 16000);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(OxidationChamberBlockEntity.this);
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

    @Override
    public int getBaseProcessTime() {
        return maxProgress;
    }

    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);

    public LazyOptional<IFluidHandler> getTankCapability() {
        return handler;
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.oxidation_chamber");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new OxidationChamberMenu(containerId, playerInv, this, this.data);
    }

    private boolean matchesFluid(OxidationChamberRecipe recipe, FluidStack tank) {
        FluidStack stack = recipe.inputFluid();

        return isSameFluidType(tank, stack);
    }

    private boolean isSameFluidType(FluidStack tank, FluidStack stack) {
        if (stack.isEmpty()) return tank.isEmpty();
        return tank.isFluidEqual(stack);
    }

    private boolean hasRecipe(OxidationChamberRecipe recipe) {
        if (recipe == null) return false;

        FluidStack f = tank.getFluid();
        FluidStack req = recipe.inputFluid();

        boolean hasEnoughDirect = isSameFluidType(f, req) && f.getAmount() >= req.getAmount()
                && isSameFluidType(f, req) && f.getAmount() >= req.getAmount();

        if (!hasEnoughDirect) return false;

        ItemStack stackIn = this.itemHandler.getStackInSlot(0);
        if (stackIn.isEmpty() || stackIn.getCount() < recipe.ingredient().count()) {
            return false;
        }

        return canOutput(recipe);
    }


    public static void tick(Level level, BlockPos pos, BlockState state, OxidationChamberBlockEntity entity) {
        if (level.isClientSide) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 4, entity);

        drainItemToTank(entity.tank, entity.itemHandler, 2, 3, entity);

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        if (canWork) {
            Optional<OxidationChamberRecipe> recipeOpt = entity.getCurrentRecipe();
            if (recipeOpt.isPresent() && entity.hasRecipe(recipeOpt.get())) {
                OxidationChamberRecipe recipe = recipeOpt.get();

                if (!entity.canOutput(recipe)) {
                    if (entity.progress > 0) {
                        entity.progress = 0;
                        setChanged(level, pos, state);
                    }
                    return;
                }

                if (entity.energyStorage.getEnergyStored() >= 50) {
                    entity.energyStorage.extractEnergy(50, false);
                    entity.progress++;

                    if (entity.progress >= entity.maxProgress) {
                        entity.craft(recipe);
                        entity.progress = 0;
                    }
                    setChanged(level, pos, state);
                }
            }
        }
    }

    private Optional<OxidationChamberRecipe> getCurrentRecipe() {
        OxidationChamberRecipe recipe = getCachedRecipe(
                OxidationChamberRecipe.class,
                List.of(tank.getFluid(), itemHandler.getStackInSlot(0)),
                () -> {
                    FluidStack fluid = tank.getFluid();
                    ItemStack stack = itemHandler.getStackInSlot(0);

                    return this.level.getRecipeManager()
                            .getAllRecipesFor(NCRecipes.OXIDATION_CHAMBER_TYPE.get())
                            .stream()
                            .filter(r -> matchesFluid(r, fluid) && r.ingredient().test(stack))
                            .findFirst()
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }

    private void craft(OxidationChamberRecipe recipe) {
        if (!recipe.inputFluid().isEmpty()) {
            tank.drain(recipe.inputFluid().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (recipe.ingredient() != null && !recipe.ingredient().ingredient().isEmpty()) {
            itemHandler.extractItem(0, recipe.ingredient().count(), false);
        }

        if (!recipe.result().isEmpty()) {
            itemHandler.insertItem(1, recipe.result().copy(), false);
        }
    }

    private boolean canOutput(OxidationChamberRecipe recipe) {
        ItemStack recipeResultItem = recipe.result();
        if (!recipeResultItem.isEmpty()) {
            ItemStack slotOut = itemHandler.getStackInSlot(0);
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
        handler.invalidate();
        itemHandlerLazyOptional.invalidate();
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inputTank", tank.writeToNBT(new CompoundTag()));
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        super.load(tag);
        tank.readFromNBT(tag.getCompound("inputTank"));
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

            if (sideMode == 1) {
                return handler.cast();
            }
            return LazyOptional.empty();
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
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 1, 2) {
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

    @Override
    public void refreshCaps() {
        super.refreshCaps();
        itemHandlerLazyOptional.invalidate();
        handler.invalidate();

        itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        handler = LazyOptional.of(() -> tank);
    }
}