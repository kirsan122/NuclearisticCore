package kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine;

import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Created by kirsan122,
 * Data: 15.12.2026,
 * Time: 13:43
 */
public class SteamTurbineRotorBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape SHAPE_Z = Block.box(6.0D, 6.0D, 0.0D, 10.0D, 10.0D, 16.0D);
    private static final VoxelShape SHAPE_X = Block.box(0.0D, 6.0D, 6.0D, 16.0D, 10.0D, 10.0D);


    public SteamTurbineRotorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            GlobalPos masterGlobal = SteamTurbogeneratorBlockEntity.getMasterPos(level, pos);
            if (masterGlobal != null && masterGlobal.dimension().equals(level.dimension())) {
                if (level.getBlockEntity(masterGlobal.pos()) instanceof SteamTurbogeneratorBlockEntity turbine) {
                    turbine.invalidateStructure();
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}