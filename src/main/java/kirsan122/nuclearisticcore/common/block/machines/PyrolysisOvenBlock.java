package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.PyrolysisOvenBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;

/**
 * Created by kirsan122,
 * Data: 04.11.2026,
 * Time: 18:08
 */
public class PyrolysisOvenBlock extends UniversalBlock<PyrolysisOvenBlockEntity> {
    public PyrolysisOvenBlock(Properties props) {
        super(props, PyrolysisOvenBlockEntity.class, NCBlockEntities.PYROLYSIS_OVEN_BE, PyrolysisOvenBlockEntity::tick);
    }
}