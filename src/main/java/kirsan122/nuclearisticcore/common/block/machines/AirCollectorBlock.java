package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.AirCollectorBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class AirCollectorBlock extends UniversalBlock<AirCollectorBlockEntity> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public AirCollectorBlock(Properties props) {
        super(props, AirCollectorBlockEntity.class, NCBlockEntities.AIR_COLLECTOR_BE, AirCollectorBlockEntity::tick);
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }
}