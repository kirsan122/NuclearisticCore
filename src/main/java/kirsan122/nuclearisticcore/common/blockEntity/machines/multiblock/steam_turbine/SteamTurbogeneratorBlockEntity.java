package kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine;

import kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine.SteamTurbogeneratorBlock;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import kirsan122.nuclearisticcore.common.init.NCFluids;
import kirsan122.nuclearisticcore.common.init.NCItems;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.inventory.SteamTurbineMenu;
import kirsan122.nuclearisticcore.common.util.NCTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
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
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Created by kirsan122,
 * Data: 11.12.2026,
 * Time: 16:53
 */
public class SteamTurbogeneratorBlockEntity extends BlockEntity implements MenuProvider {
    private final ContainerData data;
    private boolean structureValid = false;

    private int emptyBlocks = 0;
    private int bladesCount = 0;
    private float cachedEfficiency = 0;
    private int maxBladesCount = 0;
    private int steamPerTick = 0;
    private int maxSteamPerTick = 0;

    private final List<BlockPos> foundBlocks = new ArrayList<>();

    static final int MAX_LENGTH = 15;
    static final int BASE_TANK_CAP_PER_BLOCK = 4000;
    static final int BASE_TANK_CAP_PER_ROTOR = 2500;

    private final FluidTank[] tanks = new FluidTank[2];
    private final LazyOptional<IFluidHandler> inputTankHandler;
    private final LazyOptional<IFluidHandler> outputTankHandler;

    private static final Map<GlobalPos, GlobalPos> TURBINE_PARTS = new HashMap<>();

    private final EnergyStorage energyStorage = new EnergyStorage(80000, 1000, 1000000) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int received = super.receiveEnergy(maxReceive, simulate);
            if (received > 0 && !simulate) {
                setChanged();
            }
            return received;
        }
    };
    private final LazyOptional<IEnergyStorage> energyHandler = LazyOptional.of(() -> energyStorage);

    private final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.is(NCItems.STEAM_TURBINE_BLADE.get());
        }


        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide && slot == 0) {
                ItemStack input = getStackInSlot(0);
                if (!input.isEmpty() && input.is(NCItems.STEAM_TURBINE_BLADE.get())) {
                    int count = input.getCount();
                    bladesCount += count;
                    setStackInSlot(0, ItemStack.EMPTY);

                    cachedEfficiency = (bladesCount == 0) ? 0.0f : (float) (1.0 - Math.exp(-0.33 * bladesCount));
                    if (structureValid) {
                        setTanksCapacity();
                    }
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
        }
    };


    public SteamTurbogeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.STEAM_TURBOGENERATOR_BE.get(), pos, state);


        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> energyStorage.getEnergyStored();
                    case 1 -> energyStorage.getMaxEnergyStored();
                    case 2 -> bladesCount;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                bladesCount = value;
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
        tanks[0] = new FluidTank(1000) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (level != null && !level.isClientSide) {

                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
        };
        tanks[1] = new FluidTank(1000) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (level != null && !level.isClientSide) {

                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
        };
        inputTankHandler = LazyOptional.of(() -> new IFluidHandler() {
            @Override
            public int getTanks() {
                return 1;
            }

            @Override
            public @NotNull FluidStack getFluidInTank(int tank) {
                return tanks[0].getFluid();
            }

            @Override
            public int getTankCapacity(int tank) {
                return tanks[0].getCapacity();
            }

            @Override
            public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
                return tanks[0].isFluidValid(stack);
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                return tanks[0].fill(resource, action);
            }

            @Override
            public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
                return FluidStack.EMPTY;
            }

            @Override
            public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
                return FluidStack.EMPTY;
            }
        });
        outputTankHandler = LazyOptional.of(() -> new IFluidHandler() {
            @Override
            public int getTanks() {
                return 1;
            }

            @Override
            public @NotNull FluidStack getFluidInTank(int tank) {
                return tanks[1].getFluid();
            }

            @Override
            public int getTankCapacity(int tank) {
                return tanks[1].getCapacity();
            }

            @Override
            public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
                return false;
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                return 0;
            }

            @Override
            public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
                return tanks[1].drain(resource, action);
            }

            @Override
            public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
                return tanks[1].drain(maxDrain, action);
            }
        });

    }

    public void updateStructure() {
        if (level == null || level.isClientSide) return;

        if (structureValid) {
            invalidateStructure();
        }

        foundBlocks.clear();
        emptyBlocks = 0;
        maxBladesCount = 0;

        Direction genFacing = getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction back = genFacing.getOpposite();

        Direction left = back.getCounterClockWise();
        Direction right = back.getClockWise();
        BlockPos startPosMain = worldPosition.relative(back, 1).relative(left, 2).below(2);

        boolean isValid = false;

        BlockPos frontStart = worldPosition.relative(left, 2).below(2);
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                if (x == 2 && y == 2) continue;
                if ((x == 0 || x == 4) && y == 4) continue;

                BlockPos pos = frontStart.relative(right, x).above(y);
                if (!level.getBlockState(pos).is(NCTags.Blocks.STEAM_TURBINE_CASING)) {
                    return;
                }
                if (isPartOccupied(level, pos)) {
                    return;
                }
                foundBlocks.add(pos);
            }
        }


        outerLoop:
        for (int z = 0; z < MAX_LENGTH - 1; z++) {
            BlockPos sliceStart = startPosMain.relative(back, z);
            BlockPos center = sliceStart.above(2).relative(right, 2);
            BlockState centerBlock = level.getBlockState(center);

            int sliceType;
            if (centerBlock.is(NCMachineBlocks.STEAM_TURBINE_ROTOR.get())) {
                Direction rotorFacing = centerBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
                if (rotorFacing != genFacing && rotorFacing != back) {
                    break;
                }
                maxBladesCount += 1;
                sliceType = 1;
            } else if (centerBlock.is(NCTags.Blocks.STEAM_TURBINE_CASING)) {
                sliceType = 0;
            } else {
                break;
            }


            for (int x = 0; x < 5; x++) {
                for (int y = 0; y < 5; y++) {
                    BlockPos currentPos = sliceStart.relative(right, x).above(y);
                    BlockState currentBlock = level.getBlockState(currentPos);

                    if ((x == 0 || x == 4) && y == 4) {
                        continue;
                    }

                    if (sliceType == 0) {
                        // Задняя стенка: проверяем и тип блока, и занятость ЗДЕСЬ, где есть currentPos
                        if (!currentBlock.is(NCTags.Blocks.STEAM_TURBINE_CASING) || isPartOccupied(level, currentPos)) {
                            break outerLoop;
                        }
                        foundBlocks.add(currentPos);
                    } else {
                        if (x == 0 || x == 4 || y == 0 || y == 4) {
                            if (!currentBlock.is(NCTags.Blocks.STEAM_TURBINE_CASING) || isPartOccupied(level, currentPos)) {
                                break outerLoop;
                            }
                            foundBlocks.add(currentPos);
                        } else if (x == 2 && y == 2) {
                            if (isPartOccupied(level, currentPos)) {
                                break outerLoop;
                            }
                            foundBlocks.add(currentPos);
                        } else {
                            if (currentBlock.isAir()) {
                                emptyBlocks += 1;
                            } else {
                                break outerLoop;
                            }
                        }
                    }
                }
            }

            if (sliceType == 0) {
                isValid = true;
                break;
            }
        }

        if (isValid) {
            structureValid = true;
            registerPartsInMap();
            setTanksCapacity();
            steamPerTick = 20;
            maxSteamPerTick = maxBladesCount * 2500;

            BlockState genState = level.getBlockState(worldPosition);
            if (genState.hasProperty(SteamTurbogeneratorBlock.FORMED)) {
                level.setBlock(worldPosition, genState.setValue(SteamTurbogeneratorBlock.FORMED, true), 3);
            }

            for (BlockPos pos : foundBlocks) {
                if (level.getBlockEntity(pos) instanceof SteamValveBlockEntity valve) {
                    valve.setMasterPos(worldPosition);
                }
                level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
            }
            setChanged();
        }
    }

    public void invalidateStructure() {
        if (level == null || level.isClientSide) return;
        unregisterPartsFromMap();

        structureValid = false;

        BlockState genState = level.getBlockState(worldPosition);
        if (genState.hasProperty(SteamTurbogeneratorBlock.FORMED) && genState.getValue(SteamTurbogeneratorBlock.FORMED)) {
            level.setBlock(worldPosition, genState.setValue(SteamTurbogeneratorBlock.FORMED, false), 3);
        }

        for (BlockPos pos : foundBlocks) {

            if (level.getBlockEntity(pos) instanceof SteamValveBlockEntity valve) {
                valve.setMasterPos(null);
            }
            level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
        }

        foundBlocks.clear();
        emptyBlocks = 0;
        maxBladesCount = 0;
        steamPerTick = 0;
        maxSteamPerTick = 0;
        setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SteamTurbogeneratorBlockEntity entity) {
        if (level.isClientSide) return;

        if (!entity.structureValid) return;

        if (entity.tanks[0].getFluid().isEmpty()) return;

        if (entity.tanks[0].getFluidAmount() >= entity.tanks[0].getCapacity()) entity.explode(level, pos);

        if (entity.canOutput()) {
            if (entity.cachedEfficiency != 0) {
                int energyPerTick = (int) (4 * entity.steamPerTick * entity.cachedEfficiency);

                entity.energyStorage.receiveEnergy(energyPerTick, false);

                // steam : spent_steam = 10 : 1

                entity.tanks[0].drain(entity.steamPerTick, IFluidHandler.FluidAction.EXECUTE);
                entity.tanks[1].fill(new FluidStack(NCFluids.SPENT_STEAM.getSource(), entity.steamPerTick / 10), IFluidHandler.FluidAction.EXECUTE);

                setChanged(level, pos, state);
            }
        } else {
            entity.explode(level, pos);
        }
    }

    private void setTanksCapacity() {
        int capacity = emptyBlocks * BASE_TANK_CAP_PER_BLOCK + bladesCount * BASE_TANK_CAP_PER_ROTOR;

        tanks[0].setCapacity(capacity);
        tanks[1].setCapacity(capacity);
    }

    private boolean canOutput() {
        if (tanks[1].isEmpty()) return true;
        FluidTank tank = tanks[1];
        return tank.getFluidAmount() + (steamPerTick / 10) <= tank.getCapacity();
    }

    public static boolean isPartOccupied(Level level, BlockPos pos) {
        return TURBINE_PARTS.containsKey(GlobalPos.of(level.dimension(), pos));
    }

    private void explode(Level level, BlockPos pos) {
        Objects.requireNonNull(level.getNearestPlayer(
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                5.0,
                false)).sendSystemMessage(Component.literal("[Nuclearistic Core/WARN] The turbine was supposed to explode.").withStyle(ChatFormatting.YELLOW));
        //  level.explode(null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 3.5f, Level.ExplosionInteraction.BLOCK);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public int getBladesCount() {
        return bladesCount;
    }

    public int getMaxBladesCount() {
        return maxBladesCount;
    }

    public boolean isStructureValid() {
        return structureValid;
    }

    public void setSteamPerTick(int v) {
        if (v < 0) throw new IllegalArgumentException("Cannot set negative value");
        steamPerTick = v;
    }

    public int getEnergyPerTick() {
        return (int) (4 * steamPerTick * cachedEfficiency);
    }

    public int getSteamPerTick() {
        return steamPerTick;
    }

    public int getMaxSteamPerTick() {
        return maxSteamPerTick;
    }

    public void takeBlade() {
        if (bladesCount <= 0) return;

        ItemStack toInsert = new ItemStack(NCItems.STEAM_TURBINE_BLADE.get(), 1);
        if (itemHandler.insertItem(1, toInsert, true).isEmpty()) {
            bladesCount -= 1;
            itemHandler.insertItem(1, toInsert, false);

            cachedEfficiency = (bladesCount == 0) ? 0.0f : (float) (1.0 - Math.exp(-0.33 * bladesCount));
            if (steamPerTick > getMaxSteamPerTick()) {
                steamPerTick = getMaxSteamPerTick();
            }
            setChanged();
        }
    }

    public LazyOptional<IFluidHandler> getTankCapability(int tankIndex) {
        if (!structureValid) return LazyOptional.empty();
        return tankIndex == 1 ? outputTankHandler : inputTankHandler;
    }

    @Nullable
    public static GlobalPos getMasterPos(Level level, BlockPos partPos) {
        return TURBINE_PARTS.get(GlobalPos.of(level.dimension(), partPos));
    }

    public static void clearAllParts() {
        TURBINE_PARTS.clear();
    }

    private void registerPartsInMap() {
        if (level == null || level.isClientSide) return;
        GlobalPos masterGlobal = GlobalPos.of(level.dimension(), this.worldPosition);
        for (BlockPos partPos : foundBlocks) {
            TURBINE_PARTS.put(GlobalPos.of(level.dimension(), partPos), masterGlobal);
        }
    }

    private void unregisterPartsFromMap() {
        if (level == null || level.isClientSide) return;
        for (BlockPos partPos : foundBlocks) {
            TURBINE_PARTS.remove(GlobalPos.of(level.dimension(), partPos));
        }
    }

    @Override
    public void setRemoved() {
        unregisterPartsFromMap();
        super.setRemoved();
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inputTankHandler.invalidate();
        outputTankHandler.invalidate();
        energyHandler.invalidate();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("tooltip.nuclearisticcore.steam_turbine");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {

        if (!structureValid) {
            return null;
        }
        return new SteamTurbineMenu(id, inventory, this, data);
    }


    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) {
            if (!structureValid) return LazyOptional.empty();
            return energyHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.put("inputTank", tanks[0].writeToNBT(new CompoundTag()));
        tag.put("outputTank", tanks[1].writeToNBT(new CompoundTag()));
        tag.put("inventory", itemHandler.serializeNBT());

        tag.put("energy", energyStorage.serializeNBT());
        tag.putInt("emptyBlocks", emptyBlocks);
        tag.putInt("bladesCount", bladesCount);
        tag.putInt("maxBladesCount", maxBladesCount);

        tag.putBoolean("structureValid", structureValid);
        tag.putInt("steamPerTick", steamPerTick);
        tag.putInt("maxSteamPerTick", maxSteamPerTick);

        ListTag blocksList = new ListTag();
        for (BlockPos pos : foundBlocks) {
            blocksList.add(NbtUtils.writeBlockPos(pos));
        }
        tag.put("foundBlocks", blocksList);
        super.saveAdditional(tag);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);

        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }

        structureValid = tag.getBoolean("structureValid");
        emptyBlocks = tag.getInt("emptyBlocks");
        bladesCount = tag.getInt("bladesCount");
        maxBladesCount = tag.getInt("maxBladesCount");
        cachedEfficiency = (bladesCount == 0) ? 0.0f : (float) (1.0 - Math.exp(-0.33 * bladesCount));
        steamPerTick = tag.getInt("steamPerTick");
        maxSteamPerTick = tag.getInt("maxSteamPerTick");

        setTanksCapacity();

        tanks[0].readFromNBT(tag.getCompound("inputTank"));
        tanks[1].readFromNBT(tag.getCompound("outputTank"));

        foundBlocks.clear();
        if (tag.contains("foundBlocks", Tag.TAG_LIST)) {
            ListTag blocksList = tag.getList("foundBlocks", Tag.TAG_COMPOUND);
            for (int i = 0; i < blocksList.size(); i++) {
                foundBlocks.add(NbtUtils.readBlockPos(blocksList.getCompound(i)));
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && structureValid) {
            registerPartsInMap();
        }
    }

}