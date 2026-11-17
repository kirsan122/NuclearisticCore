package kirsan122.nuclearisticcore.common.blockEntity.machines;

import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.GeneratorMenu;
import kirsan122.nuclearisticcore.common.recipe.GeneratorRecipe;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GeneratorBlockEntity extends UniversalBlockEntity implements MenuProvider {
    private final int maxExtract = 20;
    private final ItemStackHandler itemHandler = new ItemStackHandler(2);

    protected final ContainerData data;
    private int litTime;
    private int maxLitTime;

    private final EnergyStorage energyStorage = new EnergyStorage(5000, 20, maxExtract) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            setChanged();
            return super.receiveEnergy(maxReceive, simulate);
        }
    };

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.GENERATOR_BE.get(), pos, state, false, false, true);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> GeneratorBlockEntity.this.litTime;
                    case 1 -> GeneratorBlockEntity.this.maxLitTime;
                    case 2 -> GeneratorBlockEntity.this.energyStorage.getEnergyStored();
                    case 3 -> GeneratorBlockEntity.this.energyStorage.getMaxEnergyStored();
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

    public static void tick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity entity) {
        if (level.isClientSide) return;

        ItemStack fuelStack = entity.itemHandler.getStackInSlot(0);
        int fuelValue = getBurnTime(level, fuelStack);

        if (entity.litTime > 0 && entity.energyStorage.getEnergyStored() < entity.energyStorage.getMaxEnergyStored()) {
            entity.litTime--;

            entity.energyStorage.receiveEnergy(20, false);

            setChanged(level, pos, state);
        }

        if (entity.litTime <= 0 && fuelValue > 0 && entity.energyStorage.getEnergyStored() < entity.energyStorage.getMaxEnergyStored()) {
            entity.maxLitTime = fuelValue;
            entity.litTime = fuelValue;

            fuelStack.shrink(1);
            setChanged(level, pos, state);
        }

        if (entity.energyStorage.getEnergyStored() > 0) {
            final boolean[] energyChanged = new boolean[]{false};

            for (Direction direction : Direction.values()) {
                if (entity.energyStorage.getEnergyStored() <= 0) break;

                BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
                if (neighbor != null) {

                    neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).ifPresent(storage -> {
                        if (storage.canReceive()) {

                            int toSend = entity.energyStorage.extractEnergy(entity.maxExtract, true);

                            if (toSend > 0) {

                                int accepted = storage.receiveEnergy(toSend, false);

                                if (accepted > 0) {

                                    entity.energyStorage.extractEnergy(accepted, false);
                                    energyChanged[0] = true;
                                }
                            }
                        }
                    });
                }
            }

            if (energyChanged[0]) {
                setChanged(level, pos, state);
            }
        }

        ItemStack batteryStack = entity.itemHandler.getStackInSlot(1);
        if (!batteryStack.isEmpty() && entity.energyStorage.getEnergyStored() > 0) {
            batteryStack.getCapability(ForgeCapabilities.ENERGY).ifPresent(batteryStorage -> {
                if (batteryStorage.canReceive()) {
                    int energyAvailable = entity.energyStorage.extractEnergy(entity.maxExtract, true);
                    if (energyAvailable > 0) {
                        int acceptedSimulate = batteryStorage.receiveEnergy(energyAvailable, true);
                        if (acceptedSimulate > 0) {
                            int realExtracted = entity.energyStorage.extractEnergy(acceptedSimulate, false);
                            batteryStorage.receiveEnergy(realExtracted, false);
                            setChanged(level, pos, state);
                        }
                    }
                }
            });
        }
    }

    private static int getBurnTime(Level level, ItemStack stack) {

        if (stack == null || stack.isEmpty()) {
            return 0;
        }

        List<GeneratorRecipe> recipes = level.getRecipeManager()
                .getAllRecipesFor(NCRecipes.GENERATOR_FUEL_TYPE.get());

        if (recipes.isEmpty()) {
            return 0;
        }

        for (GeneratorRecipe recipe : recipes) {
            int burnTime = recipe.getBurnTime(stack);

            if (burnTime > 0) {
                return burnTime;
            }
        }

        return 0;
    }


    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandlerLazyOptional.invalidate();
        energyStorageLazyOptional.invalidate();
    }


    private LazyOptional<IItemHandler> itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
    private LazyOptional<IEnergyStorage> energyStorageLazyOptional = LazyOptional.of(() -> energyStorage);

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

            return LazyOptional.empty();
        }
        if (cap == ForgeCapabilities.ENERGY) {
            if (side == null) {
                return energyStorageLazyOptional.cast();
            }
            int sideId = relativeSide.get3DDataValue();
            int sideMode = getDeviceSideMode(sideId);

            if (sideMode != 2) return LazyOptional.empty();

            return energyStorageLazyOptional.cast();
        }

        return super.getCapability(cap, side);
    }


    @Override
    public void saveAdditional(CompoundTag tag) {
        tag.put("inventory", itemHandler.serializeNBT());
        tag.put("energy", energyStorage.serializeNBT());
        tag.putInt("litTime", litTime);
        tag.putInt("maxLitTime", maxLitTime);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        litTime = tag.getInt("litTime");
        maxLitTime = tag.getInt("maxLitTime");

        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.nuclearisticcore.generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new GeneratorMenu(id, inv, this, this.data);
    }

    @Override
    public void refreshCaps() {
        this.itemHandlerLazyOptional.invalidate();
        this.energyStorageLazyOptional.invalidate();

        this.itemHandlerLazyOptional = LazyOptional.of(() -> itemHandler);
        this.energyStorageLazyOptional = LazyOptional.of(() -> energyStorage);
    }

}
