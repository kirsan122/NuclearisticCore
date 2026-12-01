package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.CatalyticReformerBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;

/**
 * Created by kirsan122,
 * Data: 24.10.2026,
 * Time: 19:22
 */
public class CatalyticReformerBlock extends UniversalBlock<CatalyticReformerBlockEntity> {
    public CatalyticReformerBlock(Properties properties) {
        super(properties, CatalyticReformerBlockEntity.class, NCBlockEntities.CATALYTIC_REFORMER_BE, CatalyticReformerBlockEntity::tick);
    }
}