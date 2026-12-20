package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.CentrifugeMenu;
import kirsan122.nuclearisticcore.common.inventory.SolderingBenchMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.SolderingRecipe;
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

import java.util.Optional;

/**
 * Created by kirsan122,
 * Data: 05.12.2026,
 * Time: 10:41
 */
public class SolderingBenchBlockEntity extends CachedRecipeBlockEntity<SolderingRecipe> implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 200;

    private final SimpleContainer inventoryWrapper = new SimpleContainer(5);

    public SolderingBenchBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.SOLDERING_BENCH_BE.get(), pos, state, true, true, true, 10000);

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(SolderingBenchBlockEntity.this);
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

    private final ItemStackHandler itemHandler = createTrackedInventory(7, java.util.Set.of(0, 1, 2, 3, 4), (slot, stack) -> {
        if (slot == 6) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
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
        return Component.translatable("block.nuclearisticcore.soldering_bench");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new SolderingBenchMenu(containerId, playerInv, this, data);
    }

    @Override
    protected @Nullable Integer progress() {
        return progress;
    }

    @Override
    protected void setProgress(int v) {
        progress = v;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SolderingBenchBlockEntity entity) {
        entity.tick(25, SpeedUpgradeItem.getCookTime(entity), level, pos, state, () -> chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 6, entity));
    }

    @Override
    protected Optional<SolderingRecipe> getCurrentRecipe() {
        SolderingRecipe recipe = getCachedRecipe(
                SolderingRecipe.class,
                java.util.List.of(itemHandler.getStackInSlot(0), itemHandler.getStackInSlot(1), itemHandler.getStackInSlot(2), itemHandler.getStackInSlot(3), itemHandler.getStackInSlot(4)),
                () -> {
                    inventoryWrapper.setItem(0, itemHandler.getStackInSlot(0));
                    inventoryWrapper.setItem(1, itemHandler.getStackInSlot(1));
                    inventoryWrapper.setItem(2, itemHandler.getStackInSlot(2));
                    inventoryWrapper.setItem(3, itemHandler.getStackInSlot(3));
                    inventoryWrapper.setItem(4, itemHandler.getStackInSlot(4));
                    return level.getRecipeManager()
                            .getRecipeFor(NCRecipes.SOLDERING.get(), inventoryWrapper, level)
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }

    @Override
    protected boolean canOutput(SolderingRecipe recipe) {
        assert level != null;
        ItemStack resultItem = recipe.getResultItem(level.registryAccess());
        ItemStack outputSlot = itemHandler.getStackInSlot(5);

        if (outputSlot.isEmpty()) return true;

        if (!ItemStack.isSameItemSameTags(outputSlot, resultItem)) return false;

        return (outputSlot.getCount() + resultItem.getCount()) <= outputSlot.getMaxStackSize();
    }

    @Override
    protected void craft(SolderingRecipe recipe) {
        assert level != null;

        itemHandler.extractItem(0, recipe.ingredients()[0].count(), false);
        itemHandler.extractItem(1, recipe.ingredients()[1].count(), false);
        itemHandler.extractItem(2, recipe.ingredients()[2].count(), false);
        itemHandler.extractItem(3, recipe.ingredients()[3].count(), false);
        itemHandler.extractItem(4, recipe.ingredients()[4].count(), false);
        itemHandler.insertItem(5, recipe.result().copy(), false);

    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        Direction blockFacing = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction relativeSide = GuiData.getRelativeSide(blockFacing, side);

        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == null) {
                return itemHandlerLazyOptional.cast();
            }

            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode == 1) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 0, 5)).cast();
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
        if (cap == ForgeCapabilities.ENERGY) {
            return func_1911(cap, side, relativeSide);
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
