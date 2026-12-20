package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.api.IUpgradableBE;
import kirsan122.nuclearisticcore.api.upgrades.IEnergyUpgrade;
import kirsan122.nuclearisticcore.common.item.upgrades.EnergyUpgradeItem;
import kirsan122.nuclearisticcore.common.item.upgrades.SpeedUpgradeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

/**
 * Created by kirsan122,
 * Data: 17.11.2026,
 * Time: 16:53
 */
public abstract class CachedRecipeBlockEntity<RC> extends UniversalBlockEntity {
    protected final Map<Integer, Recipe<?>> recipeCache = new HashMap<>();
    protected final Map<Integer, Boolean> dirtyFlags = new HashMap<>();
    protected final Map<Integer, List<Object>> lastSignatureCache = new HashMap<>();

    public CachedRecipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean hasRedstone, boolean hasUpgrades, boolean hasSideConfig, int energyCapacity) {
        super(type, pos, state, hasRedstone, hasUpgrades, hasSideConfig, energyCapacity);
    }

    protected @Nullable Integer progress() {
        return null;
    }

    protected void setProgress(int value) {
    }

    protected abstract Optional<RC> getCurrentRecipe();

    protected abstract boolean canOutput(RC recipe);

    protected abstract void craft(RC recipe);

    protected boolean tick(int energyPerTick, FluidTank tank, Level level, BlockPos pos, BlockState state, @Nullable Runnable action) {
        return tick(energyPerTick, 1, tank, level, pos, state, action);
    }

    protected boolean tick(int energyPerTick, int maxProgress, Level level, BlockPos pos, BlockState state, @Nullable Runnable action) {
        return tick(energyPerTick, maxProgress, null, level, pos, state, action);
    }

    protected boolean tick(int energyPerTick, int maxProgress, @Nullable FluidTank tank, Level level, BlockPos pos, BlockState state, @Nullable Runnable action) {
        if (level.isClientSide) return false;

        if (action != null) {
            action.run();
        }

        if (this instanceof IEnergyUpgrade) {
            energyStorage.setCapacity(EnergyUpgradeItem.getMaxEnergy((IUpgradableBE & IEnergyUpgrade) this));
        }

        Integer currentProgress = progress();

        if (tank != null && tank.isEmpty()) {
            if (currentProgress != null && currentProgress > 0) {
                setProgress(0);
                setChanged(level, pos, state);
            }
            return false;
        }

        boolean canWork = true;
        if (isRedstoneConfigurable()) {
            assert redstoneComp != null;
            canWork = redstoneComp.getRedstoneMode().canWork(level.hasNeighborSignal(pos));
        }

        boolean isCrafting = false;

        if (canWork) {
            var recipeOpt = getCurrentRecipe();

            if (recipeOpt.isPresent()) {
                var recipe = recipeOpt.get();
                int currentEnergyConsumption = SpeedUpgradeItem.getEnergyUsage(energyPerTick, getUpgradeSlots());

                if (canOutput(recipe) && energyStorage.getEnergyStored() >= currentEnergyConsumption) {
                    isCrafting = true;
                    energyStorage.extractEnergy(currentEnergyConsumption, false);

                    boolean shouldCraftNow;
                    if (currentProgress == null) {
                        shouldCraftNow = true;
                    } else {
                        int nextProgress = currentProgress + 1;
                        setProgress(nextProgress);
                        shouldCraftNow = nextProgress >= maxProgress;
                    }

                    if (shouldCraftNow) {
                        craft(recipe);
                        if (currentProgress != null) {
                            setProgress(0);
                        }

                        var nextRecipe = getCurrentRecipe();
                        boolean canContinue = nextRecipe.isPresent() && canOutput(nextRecipe.get());
                        isCrafting = canContinue && energyStorage.getEnergyStored() >= currentEnergyConsumption;
                    }
                    setChanged(level, pos, state);
                } else if (currentProgress != null && currentProgress > 0) {
                    setProgress(currentProgress - 1);
                    setChanged(level, pos, state);
                }
            } else if (currentProgress != null && currentProgress > 0) {
                setProgress(0);
                setChanged(level, pos, state);
            }
        }

        return isCrafting;
    }


    public void markRecipeDirty(int cacheChannel) {
        dirtyFlags.put(cacheChannel, true);
    }

    public void markAllRecipesDirty() {
        dirtyFlags.clear();
        recipeCache.clear();
        lastSignatureCache.clear();
    }

    @Nullable
    protected <R extends Recipe<?>> R getCachedRecipe(Class<R> recipeClass, List<Object> signature, Supplier<@Nullable R> finder) {
        return getCachedRecipe(0, recipeClass, signature, finder);
    }

    @Nullable
    protected <R extends Recipe<?>> R getCachedRecipe(int cacheChannel, Class<R> recipeClass, List<Object> signature, Supplier<@Nullable R> finder) {
        if (this.level == null) return null;

        boolean isDirty = dirtyFlags.getOrDefault(cacheChannel, true);

        if (isDirty) {
            List<Object> currentTypeSignature = buildTypeSignature(signature);
            List<Object> previousTypeSignature = lastSignatureCache.get(cacheChannel);

            if (!Objects.equals(currentTypeSignature, previousTypeSignature)) {
                R found = finder.get();
                recipeCache.put(cacheChannel, found);
                lastSignatureCache.put(cacheChannel, currentTypeSignature);
            }

            dirtyFlags.put(cacheChannel, false);
        }

        Recipe<?> cached = recipeCache.get(cacheChannel);
        if (recipeClass.isInstance(cached)) {
            return recipeClass.cast(cached);
        }
        return null;
    }

    private List<Object> buildTypeSignature(List<Object> rawInputs) {
        List<Object> result = new ArrayList<>(rawInputs.size());
        for (Object obj : rawInputs) {
            if (obj instanceof ItemStack stack) {
                if (stack.isEmpty()) {
                    result.add(ItemStack.EMPTY);
                } else {
                    result.add(stack.getItem());
                    result.add(stack.getCount());
                }
            } else if (obj instanceof net.minecraftforge.fluids.FluidStack fluidStack) {
                if (fluidStack.isEmpty()) {
                    result.add(FluidStack.EMPTY);
                } else {
                    result.add(fluidStack.getFluid());
                    result.add(fluidStack.getAmount());
                }
            } else {
                result.add(obj);
            }
        }
        return result;
    }

    protected ItemStackHandler createTrackedInventory(int size, Set<Integer> inputSlots, ItemValidator validator) {
        return new ItemStackHandler(size) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                if (inputSlots.contains(slot)) {
                    onInputSlotChanged(slot);
                }
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return validator.isValid(slot, stack);
            }
        };
    }

    protected void onInputSlotChanged(int slot) {
        markRecipeDirty(0);
    }

    protected FluidTank createTrackedOutputTank(int capacity) {
        return createTrackedTank(capacity, false);
    }

    protected FluidTank createTrackedTank(int capacity, boolean isInputTank) {
        return createTrackedTank(capacity, isInputTank ? 0 : -1);
    }

    protected FluidTank createTrackedTank(int capacity, int cacheChannel) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (level != null && !level.isClientSide) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
                if (cacheChannel >= 0) {
                    markRecipeDirty(cacheChannel);
                }
            }
        };
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        markAllRecipesDirty();
    }

    @FunctionalInterface
    public interface ItemValidator {
        boolean isValid(int slot, @NotNull ItemStack stack);
    }
}
