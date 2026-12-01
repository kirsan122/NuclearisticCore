package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.block.machines.CrusherBlock;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.CrusherMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.CrusherRecipe;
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
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CrusherBlockEntity extends CachedRecipeBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 180;

    private final SimpleContainer inventoryWrapper = new SimpleContainer(4);

    public CrusherBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.CRUSHER_BE.get(), pos, state, true, true, true, 8500);

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(CrusherBlockEntity.this);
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

    private final ItemStackHandler itemHandler = createTrackedInventory(4, java.util.Set.of(0), (slot, stack) -> {
        if (slot == 1) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();

        return true;
    });

    @Override
    public int getBaseProcessTime() {
        return maxProgress;
    }

    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);

    @Override
    public void refreshCaps() {
        super.refreshCaps();
        itemHandlerLazyOptional.invalidate();

        itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.crusher");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new CrusherMenu(containerId, playerInv, this, this.data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CrusherBlockEntity entity) {
        if (level.isClientSide()) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 1, entity);

        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }
        boolean isCrafting = false;

        if (canWork) {
            Optional<CrusherRecipe> recipe = entity.getCurrentRecipe();
            boolean canCraft = recipe.isPresent() && entity.canInsertIntoOutputSlot(recipe.get());

            if (canCraft) {
                CrusherRecipe currentRecipe = recipe.get();

                int currentMaxProgress = SpeedUpgradeItem.getCookTime(entity);
                int currentEnergyConsumption = SpeedUpgradeItem.getEnergyUsage(20, entity.getUpgradeSlots());

                if (entity.energyStorage.getEnergyStored() >= currentEnergyConsumption) {
                    isCrafting = true;
                    entity.energyStorage.consumeEnergyDirect(currentEnergyConsumption);

                    entity.progress++;
                    setChanged(level, pos, state);

                    if (entity.progress >= currentMaxProgress) {
                        entity.craftItem(currentRecipe);
                        entity.progress = 0;


                        Optional<CrusherRecipe> nextRecipe = entity.getCurrentRecipe();
                        boolean canContinue = nextRecipe.isPresent() && entity.canInsertIntoOutputSlot(nextRecipe.get());

                        isCrafting = canContinue && entity.energyStorage.getEnergyStored() >= SpeedUpgradeItem.getEnergyUsage(20, entity.getUpgradeSlots());
                    }
                }
            } else {
                entity.progress = 0;
            }
        }


        if (state.getValue(CrusherBlock.ACTIVE) != isCrafting) {
            level.setBlock(pos, state.setValue(CrusherBlock.ACTIVE, isCrafting), 3);
        }
    }


    private Optional<CrusherRecipe> getCurrentRecipe() {
        CrusherRecipe recipe = getCachedRecipe(
                CrusherRecipe.class,
                List.of(itemHandler.getStackInSlot(0)),
                () -> {
                    inventoryWrapper.setItem(0, itemHandler.getStackInSlot(0));
                    return level.getRecipeManager()
                            .getRecipeFor(NCRecipes.CRUSHER_RECIPE_TYPE.get(), inventoryWrapper, level)
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }


    private boolean canInsertIntoOutputSlot(CrusherRecipe recipe) {
        ItemStack mainOut = this.itemHandler.getStackInSlot(2);
        boolean canMain = mainOut.isEmpty() || (ItemStack.isSameItemSameTags(mainOut, recipe.result()) &&
                (mainOut.getCount() + recipe.result().getCount() <= mainOut.getMaxStackSize()));


        if (!recipe.resultSecond().isEmpty()) {
            ItemStack secondOut = this.itemHandler.getStackInSlot(3);
            boolean canSecond = secondOut.isEmpty() || (ItemStack.isSameItemSameTags(secondOut, recipe.resultSecond()) &&
                    (secondOut.getCount() + recipe.resultSecond().getCount() <= secondOut.getMaxStackSize()));
            return canMain && canSecond;
        }

        return canMain;
    }

    private void craftItem(CrusherRecipe recipe) {
        assert this.level != null;

        this.itemHandler.extractItem(0, 1, false);
        this.itemHandler.insertItem(2, recipe.result().copy(), false);

        if (!recipe.resultSecond().isEmpty()) {
            if (this.level.random.nextFloat() <= recipe.secondChance()) {
                this.itemHandler.insertItem(3, recipe.resultSecond().copy(), false);
            }
        }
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
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(this));
        super.load(tag);
        progress = tag.getInt("progress");

        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
    }
}