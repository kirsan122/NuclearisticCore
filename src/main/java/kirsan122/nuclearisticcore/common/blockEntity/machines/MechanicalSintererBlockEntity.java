package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.MechanicalSintererMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.SinteringRecipe;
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

public class MechanicalSintererBlockEntity extends CachedRecipeBlockEntity<SinteringRecipe> implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 200;
    private final SimpleContainer inventoryWrapper = new SimpleContainer(4);

    public MechanicalSintererBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.MECHANICAL_SINTERER_BE.get(), pos, state, true, true, true, 8500);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(MechanicalSintererBlockEntity.this);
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

    private final ItemStackHandler itemHandler = createTrackedInventory(4, java.util.Set.of(0, 1), (slot, stack) -> {
        if (slot == 3) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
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
        return Component.translatable("block.nuclearisticcore.mechanical_sinterer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new MechanicalSintererMenu(containerId, playerInv, this, this.data);
    }

    @Override
    protected @Nullable Integer progress() {
        return progress;
    }

    @Override
    protected void setProgress(int v) {
        progress = v;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MechanicalSintererBlockEntity entity) {
        entity.tick(20, SpeedUpgradeItem.getCookTime(entity), level, pos, state, () -> chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 3, entity));
    }

    @Override
    protected Optional<SinteringRecipe> getCurrentRecipe() {
        SinteringRecipe recipe = getCachedRecipe(
                SinteringRecipe.class,
                List.of(itemHandler.getStackInSlot(0), itemHandler.getStackInSlot(1)),
                () -> {
                    inventoryWrapper.setItem(0, itemHandler.getStackInSlot(0));
                    inventoryWrapper.setItem(1, itemHandler.getStackInSlot(1));
                    return level.getRecipeManager()
                            .getRecipeFor(NCRecipes.SINTERING.get(), inventoryWrapper, level)
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }

    @Override
    protected boolean canOutput(SinteringRecipe recipe) {

        ItemStack mainOut = itemHandler.getStackInSlot(2);

        return mainOut.isEmpty() || (ItemStack.isSameItemSameTags(mainOut, recipe.result()) &&
                (mainOut.getCount() + recipe.result().getCount() <= mainOut.getMaxStackSize()));
    }

    @Override
    protected void craft(SinteringRecipe recipe) {
        assert level != null;

        itemHandler.extractItem(0, recipe.baseInput().count(), false);
        itemHandler.extractItem(1, recipe.infusorInput().count(), false);

        itemHandler.insertItem(2, recipe.result().copy(), false);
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