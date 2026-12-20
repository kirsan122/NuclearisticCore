package kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine;

import kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine.SteamValveBlock;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Created by kirsan122,
 * Data: 13.12.2026,
 * Time: 18:51
 */
public class SteamValveBlockEntity extends BlockEntity {
    @Nullable
    private BlockPos masterPos = null;

    public SteamValveBlockEntity(BlockPos pos, BlockState state) {
        super(NCBlockEntities.STEAM_VALVE_BE.get(), pos, state);
    }

    public final void setMasterPos(@Nullable BlockPos pos) {
        masterPos = pos;
    }

    public final @Nullable BlockPos getMasterPos() { return masterPos;}

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (masterPos != null) {
            tag.put("masterPos", NbtUtils.writeBlockPos(masterPos));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        if (tag.contains("masterPos"))
            masterPos = NbtUtils.readBlockPos(tag.getCompound("masterPos"));
        super.load(tag);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (masterPos == null) return LazyOptional.empty();
        assert level != null;
        var masterBe = level.getBlockEntity(masterPos);
        var thisBlock = level.getBlockState(worldPosition);

        if (masterBe instanceof SteamTurbogeneratorBlockEntity entity) {
            if (cap == ForgeCapabilities.FLUID_HANDLER) {
                if (thisBlock.getValue(SteamValveBlock.IS_OUTPUT)) return entity.getTankCapability(1).cast();
                if (!thisBlock.getValue(SteamValveBlock.IS_OUTPUT)) return entity.getTankCapability(0).cast();
            }
        }

        return super.getCapability(cap, side);
    }
}