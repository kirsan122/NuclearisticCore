package kirsan122.nuclearisticcore.common.block.machines;


import kirsan122.nuclearisticcore.common.blockEntity.machines.ElectricFurnaceBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class ElectricFurnaceBlock extends UniversalBlock<ElectricFurnaceBlockEntity> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public ElectricFurnaceBlock(Properties properties) {
        super(properties, ElectricFurnaceBlockEntity.class, NCBlockEntities.ELECTRIC_FURNACE_BE, ElectricFurnaceBlockEntity::tick);
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }
}