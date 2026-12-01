package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.MechanicalSintererBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MechanicalSintererBlock extends UniversalBlock<MechanicalSintererBlockEntity> {
    protected static final VoxelShape SHAPE = Shapes.or(
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 3.0D, 16.0D),
            Block.box(0.0D, 3.0D, 5.0D, 16.0D, 16.0D, 16.0D),
            Block.box(5.0D, 3.0D, 0.0D, 11.0D, 14.0D, 5.0D)
    ).optimize();
    protected static final VoxelShape SHAPE_EAST = rotateShape(Direction.NORTH, Direction.EAST, SHAPE);
    protected static final VoxelShape SHAPE_SOUTH = rotateShape(Direction.NORTH, Direction.SOUTH, SHAPE);
    protected static final VoxelShape SHAPE_WEST = rotateShape(Direction.NORTH, Direction.WEST, SHAPE);


    public MechanicalSintererBlock(Properties props) {
        super(props, MechanicalSintererBlockEntity.class, NCBlockEntities.MECHANICAL_SINTERER_BE, MechanicalSintererBlockEntity::tick);
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> SHAPE_EAST;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            default -> SHAPE;
        };
    }
    public static VoxelShape rotateShape(Direction from, Direction to, VoxelShape shape) {
        VoxelShape[] buffer = new VoxelShape[]{ shape, Shapes.empty() };
        int times = (to.get2DDataValue() - from.get2DDataValue() + 4) % 4;
        for (int i = 0; i < times; i++) {
            buffer[0].forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> buffer[1] = Shapes.or(buffer[1],
                    Block.box(16.0D - maxZ * 16.0D, minY * 16.0D, minX * 16.0D,
                            16.0D - minZ * 16.0D, maxY * 16.0D, maxX * 16.0D)
            ));
            buffer[0] = buffer[1];
            buffer[1] = Shapes.empty();
        }
        return buffer[0];
    }
}