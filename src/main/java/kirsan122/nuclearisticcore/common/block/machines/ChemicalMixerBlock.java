package kirsan122.nuclearisticcore.common.block.machines;

import kirsan122.nuclearisticcore.common.blockEntity.machines.ChemicalMixerBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCBlockEntities;
import net.minecraft.core.Direction;

/**
 * Created by kirsan122,
 * Data: 30.10.2026,
 * Time: 8:08
 */
public class ChemicalMixerBlock extends UniversalBlock<ChemicalMixerBlockEntity> {
    public ChemicalMixerBlock(Properties properties) {
        super(properties, ChemicalMixerBlockEntity.class, NCBlockEntities.CHEMICAL_MIXER_BE, ChemicalMixerBlockEntity::tick);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH));
    }
}