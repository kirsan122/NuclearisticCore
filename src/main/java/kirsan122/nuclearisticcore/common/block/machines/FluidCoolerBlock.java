package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.FluidCoolerBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.core.Direction;

public class FluidCoolerBlock extends UniversalBlock<FluidCoolerBlockEntity> {
    public FluidCoolerBlock(Properties props) {
        super(props, FluidCoolerBlockEntity.class, NCBlockEntities.FLUID_COOLER_BE, FluidCoolerBlockEntity::tick);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH));
    }
}