package kirsan122.nuclearisticcore.common.worldgen.feature;

import com.mojang.serialization.Codec;
import kirsan122.nuclearisticcore.common.init.NCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by kirsan122,
 * Data: 08.12.2026,
 * Time: 16:49
 */
public class AshenCloverFeature extends Feature<NoneFeatureConfiguration> {
    public AshenCloverFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var random = context.random();
        var blockPos = context.origin();

        if (!level.getBlockState(blockPos.below()).isSolid() || !level.getBlockState(blockPos.below()).is(BlockTags.DIRT)) return false;

        int northW = random.nextInt(1, 4);
        int southW = random.nextInt(1, 4);
        int westW = random.nextInt(1, 4);
        int eastW = random.nextInt(1, 4);

        BlockState baseState = NCBlocks.ASHEN_CLOVER.get().defaultBlockState();

        boolean success = false;
        for (int i = -southW; i <= northW; i++) {
            for (int j = -westW; j <= eastW; j++) {
                int distance = i * i + j * j;
                if (9 > distance) {
                    int amount;
                    if (distance <= 1) {
                        amount = 4;
                    } else if (distance <= 3) {
                        amount = random.nextInt(2, 4);
                    } else {
                        amount = 1;
                    }
                    BlockPos pos = new BlockPos(blockPos.getX() + i,
                            level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX() + i, blockPos.getZ() + j),
                            blockPos.getZ() + j);


                    BlockState state = baseState
                            .setValue(PinkPetalsBlock.FACING, Direction.from2DDataValue(random.nextInt(4)))
                            .setValue(PinkPetalsBlock.AMOUNT, amount);

                    BlockState block = level.getBlockState(pos);
                    if ((block.isAir() || block.is(BlockTags.REPLACEABLE_BY_TREES))
                            && level.getBlockState(pos.below()).is(BlockTags.DIRT)) {
                        level.setBlock(pos, state, 2);
                    }
                }
            }
        }

        return success;
    }
}
