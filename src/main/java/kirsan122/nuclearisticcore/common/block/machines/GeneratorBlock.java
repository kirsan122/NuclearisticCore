package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.GeneratorBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class GeneratorBlock extends UniversalBlock<GeneratorBlockEntity> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public GeneratorBlock(Properties props) {
        super(props.lightLevel(state -> state.getValue(ACTIVE) ? 13 : 0), GeneratorBlockEntity.class, NCBlockEntities.GENERATOR_BE, GeneratorBlockEntity::tick);
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }
}