package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.api.upgrades.ISpeedUpgrade;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.CentrifugeMenu;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import kirsan122.nuclearisticcore.common.recipe.CentrifugeRecipe;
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
 * Data: 17.11.2026,
 * Time: 16:27
 */
public class CentrifugeBlockEntity extends CachedRecipeBlockEntity implements MenuProvider, ISpeedUpgrade, IEnergyUpgrade {
    protected final ContainerData data;
    private int progress = 0;
    private final int maxProgress = 300;

    private final SimpleContainer inventoryWrapper = new SimpleContainer(4);

    public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.CENTRIFUGE_BE.get(), pos, state, true, true, true, 16000);

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> SpeedUpgradeItem.getCookTime(CentrifugeBlockEntity.this);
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

    private final ItemStackHandler itemHandler = createTrackedInventory(6, java.util.Set.of(0), (slot, stack) -> {
        if (slot == 5) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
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
        return Component.translatable("block.nuclearisticcore.centrifuge");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new CentrifugeMenu(containerId, playerInv, this, data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CentrifugeBlockEntity entity) {
        if (level.isClientSide()) return;

        chargeFromEnergySlot(entity.energyStorage, entity.itemHandler, 5, entity);

        entity.energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy(entity));

        boolean canWork = true;
        if (entity.isRedstoneConfigurable()) {
            assert entity.redstoneComp != null;
            canWork = entity.redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }

        if (canWork) {
            Optional<CentrifugeRecipe> recipe = entity.getCurrentRecipe();
            boolean canCraft = recipe.isPresent() && entity.canInsertIntoOutputSlot(recipe.get());

            if (canCraft) {
                CentrifugeRecipe currentRecipe = recipe.get();

                int currentMaxProgress = SpeedUpgradeItem.getCookTime(entity);
                int currentEnergyConsumption = SpeedUpgradeItem.getEnergyUsage(40, entity.getUpgradeSlots());

                if (entity.energyStorage.getEnergyStored() >= currentEnergyConsumption) {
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

    private Optional<CentrifugeRecipe> getCurrentRecipe() {
        CentrifugeRecipe recipe = getCachedRecipe(
                CentrifugeRecipe.class,
                java.util.List.of(itemHandler.getStackInSlot(0)),
                () -> {
                    inventoryWrapper.setItem(0, itemHandler.getStackInSlot(0));
                    return level.getRecipeManager()
                            .getRecipeFor(NCRecipes.CENTRIFUGE_TYPE.get(), inventoryWrapper, level)
                            .orElse(null);
                }
        );
        return Optional.ofNullable(recipe);
    }


    private boolean canInsertIntoOutputSlot(CentrifugeRecipe recipe) {
        for (int i = 0; i < 4; i++) {
            ItemStack out = itemHandler.getStackInSlot(i + 1);
            boolean canMain = out.isEmpty() || (ItemStack.isSameItemSameTags(out, recipe.results()[i]) &&
            (out.getCount() + recipe.results()[i].getCount() <= out.getMaxStackSize()));
            if (!canMain) return false;
        }
        return true;
    }

    private void craftItem(CentrifugeRecipe recipe) {
        assert level != null;

        itemHandler.extractItem(0, 1, false);
        itemHandler.insertItem(1, recipe.results()[0].copy(), false);
        itemHandler.insertItem(2, recipe.results()[1].copy(), false);
        itemHandler.insertItem(3, recipe.results()[2].copy(), false);
        itemHandler.insertItem(4, recipe.results()[3].copy(), false);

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
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 0, 1)).cast();
            }

            if (sideMode == 2) {
                return LazyOptional.of(() -> new RangedWrapper(itemHandler, 1, 5) {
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