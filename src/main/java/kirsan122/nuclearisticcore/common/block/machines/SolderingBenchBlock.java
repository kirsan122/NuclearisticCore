package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.SolderingBenchBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;

/**
 * Created by kirsan122,
 * Data: 06.12.2026,
 * Time: 13:57
 */
public class SolderingBenchBlock extends UniversalBlock<SolderingBenchBlockEntity> {
    public SolderingBenchBlock(Properties props) {
        super(props, SolderingBenchBlockEntity.class, NCBlockEntities.SOLDERING_BENCH_BE, SolderingBenchBlockEntity::tick);
    }
}
