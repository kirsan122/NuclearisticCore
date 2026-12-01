package kirsan122.nuclearisticcore.common.blockEntity.machines;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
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
public abstract class CachedRecipeBlockEntity extends UniversalBlockEntity {
    protected final Map<Integer, Recipe<?>> recipeCache = new HashMap<>();
    protected final Map<Integer, Boolean> dirtyFlags = new HashMap<>();
    protected final Map<Integer, List<Object>> lastSignatureCache = new HashMap<>();

    public CachedRecipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean hasRedstone, boolean hasUpgrades, boolean hasSideConfig, int energyCapacity) {
        super(type, pos, state, hasRedstone, hasUpgrades, hasSideConfig, energyCapacity);
    }

    public void markRecipeDirty() {
        markRecipeDirty(0);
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
                result.add(stack.isEmpty() ? ItemStack.EMPTY : stack.getItem());
            } else if (obj instanceof net.minecraftforge.fluids.FluidStack fluidStack) {
                result.add(fluidStack.isEmpty() ? FluidStack.EMPTY : fluidStack.getFluid());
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
