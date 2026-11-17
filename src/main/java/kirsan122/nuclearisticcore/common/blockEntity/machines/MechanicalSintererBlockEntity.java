package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.RedstoneModes;
import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.energy.DynamicEnergyStorage;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.MechanicalSintererMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.MechanicalSintererRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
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
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class MechanicalSintererBlockEntity extends UniversalBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    private final int maxEnergyStorage = 8500;
    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 200;
    private final SimpleContainer inventoryWrapper = new SimpleContainer(4);
    private MechanicalSintererRecipe cachedRecipe = null;
    public boolean inventoryChanged = true;

    public MechanicalSintererBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.MECHANICAL_SINTERER_BE.get(), pos, state, true, true, true);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> MechanicalSintererBlockEntity.this.progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(MechanicalSintererBlockEntity.this);
                    case 2 -> MechanicalSintererBlockEntity.this.energyStorage.getEnergyStored();
                    case 3 -> MechanicalSintererBlockEntity.this.energyStorage.getMaxEnergyStored();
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

    private final ItemStackHandler itemHandler = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (slot != 3) {
                inventoryChanged = true;
            }
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {

            if (slot == 3) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();

            return super.isItemValid(slot, stack);
        }
    };

    @Override
    public int getBaseProcessTime() {
        return maxProgress;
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

    @Override
    public void refreshCaps() {
        this.itemHandlerLazyOptional.invalidate();
        this.energyStorageLazyOptional.invalidate();


        this.itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        this.energyStorageLazyOptional = LazyOptional.of(() -> createEnergyStorageWrapper(this.energyStorage));
    }


    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.mechanical_sinterer");
    }

    @Override
    public int getMaxEnergy() {
        return maxEnergyStorage;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new MechanicalSintererMenu(containerId, playerInv, this, this.data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MechanicalSintererBlockEntity entity) {
        if (level.isClientSide()) return;
        if (!state.is(NCMachineBlocks.MECHANICAL_SINTERER.get())) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 3, entity);

        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        if (canWork) {
            Optional<MechanicalSintererRecipe> recipe = entity.getCurrentRecipe();
            boolean canCraft = recipe.isPresent() && entity.canInsertIntoOutputSlot(recipe.get());

            if (canCraft) {
                MechanicalSintererRecipe currentRecipe = recipe.get();

                int currentMaxProgress = SpeedUpgradeItem.getCookTime(entity);
                int currentEnergyConsumption = SpeedUpgradeItem.getEnergyUsage(20, entity.getUpgradeSlots());

                boolean hasEnoughEnergy = entity.energyStorage.getEnergyStored() >= currentEnergyConsumption;

                if (hasEnoughEnergy) {
                    entity.energyStorage.consumeEnergyDirect(currentEnergyConsumption);

                    entity.progress++;
                    setChanged(level, pos, state);

                    if (entity.progress >= currentMaxProgress) {
                        entity.craftItem(currentRecipe);
                        entity.progress = 0;
                    }
                }
            } else {
                entity.progress = 0;
            }
        }
    }


    private Optional<MechanicalSintererRecipe> getCurrentRecipe() {
        assert this.level != null;


        if (!this.inventoryChanged && this.cachedRecipe != null) {
            return Optional.of(this.cachedRecipe);
        }


        this.inventoryWrapper.setItem(0, this.itemHandler.getStackInSlot(0));
        this.inventoryWrapper.setItem(1, this.itemHandler.getStackInSlot(1));
        this.inventoryWrapper.setItem(2, this.itemHandler.getStackInSlot(2));
        this.inventoryWrapper.setItem(3, this.itemHandler.getStackInSlot(3));


        Optional<MechanicalSintererRecipe> recipeMatch = this.level.getRecipeManager().getRecipeFor(NCRecipes.MECHANICAL_SINTERER_TYPE.get(), this.inventoryWrapper, this.level);


        this.cachedRecipe = recipeMatch.orElse(null);
        this.inventoryChanged = false;

        return recipeMatch;
    }

    private boolean canInsertIntoOutputSlot(MechanicalSintererRecipe recipe) {

        ItemStack mainOut = this.itemHandler.getStackInSlot(2);

        return mainOut.isEmpty() || (ItemStack.isSameItemSameTags(mainOut, recipe.result()) &&
                (mainOut.getCount() + recipe.result().getCount() <= mainOut.getMaxStackSize()));
    }

    private void craftItem(MechanicalSintererRecipe recipe) {
        assert this.level != null;

        this.itemHandler.extractItem(0, recipe.baseInput().getCount(), false);
        this.itemHandler.extractItem(1, recipe.infusorInput().getCount(), false);

        this.itemHandler.insertItem(2, recipe.result().copy(), false);


        this.inventoryChanged = true;
    }


    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {

        Direction blockFacing = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction relativeSide = GuiData.getRelativeSide(blockFacing, side);

        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == null) {
                return itemHandlerLazyOptional.cast();
            }

            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 1) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 0, 2)).cast();
            }

            if (sideMode == 2) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 2, 3) {
                    @Override
                    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                        return stack;
                    }
                }).cast();
            }

            return LazyOptional.empty();
        }

        if (cap == ForgeCapabilities.ENERGY) {
            if (side == null) {
                return energyStorageLazyOptional.cast();
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode != 1) return LazyOptional.empty();

            return energyStorageLazyOptional.cast();
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptional.invalidate();
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inventory", itemHandler.serializeNBT());
        tag.put("energy", energyStorage.serializeNBT());
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        progress = tag.getInt("progress");

        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));

        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }

        inventoryChanged = true;
    }
}