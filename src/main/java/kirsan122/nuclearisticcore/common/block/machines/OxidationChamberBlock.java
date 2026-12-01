package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.OxidationChamberBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;

/**
 * Created by kirsan122,
 * Data: 30.11.2026,
 * Time: 19:08
 */
public class OxidationChamberBlock extends UniversalBlock<OxidationChamberBlockEntity> {
    public OxidationChamberBlock(Properties properties) {
        super(properties, OxidationChamberBlockEntity.class, NCBlockEntities.OXIDATION_CHAMBER_BE, OxidationChamberBlockEntity::tick);
    }
}