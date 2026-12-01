package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.CentrifugeBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;

/**
 * Created by kirsan122,
 * Data: 20.11.2026,
 * Time: 17:38
 */
public class CentrifugeBlock extends UniversalBlock<CentrifugeBlockEntity> {
    public CentrifugeBlock(Properties props) {
        super(props, CentrifugeBlockEntity.class, NCBlockEntities.CENTRIFUGE_BE, CentrifugeBlockEntity::tick);
    }
}