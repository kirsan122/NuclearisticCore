package kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine;

import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamValveBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Created by kirsan122,
 * Data: 11.12.2026,
 * Time: 16:50
 */
public class SteamValveBlock extends BaseSteamTurbineCasingBlock {
    public static final BooleanProperty IS_OUTPUT = BooleanProperty.create("is_output");

    public SteamValveBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(IS_OUTPUT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(IS_OUTPUT);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamValveBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
        if (level.isClientSide) return InteractionResult.sidedSuccess(true);
        var be = level.getBlockEntity(pos);

        if (be instanceof SteamValveBlockEntity blockEntity) {

            if (player.getItemInHand(hand).is(NCItems.TUNER.get())) {
                BlockState block = level.getBlockState(pos);
                level.setBlock(pos, block.setValue(SteamValveBlock.IS_OUTPUT, !block.getValue(SteamValveBlock.IS_OUTPUT)), 3);
                blockEntity.invalidateCaps();
                level.updateNeighborsAt(pos, this);
                return InteractionResult.sidedSuccess(false);
            }

            var masterPos = blockEntity.getMasterPos();

            if (masterPos == null) return super.use(state, level, pos, player, hand, result);

            if (level.getBlockEntity(masterPos) instanceof SteamTurbogeneratorBlockEntity entity) {
                if (!entity.isStructureValid()) {
                    return InteractionResult.FAIL;
                }

                NetworkHooks.openScreen((ServerPlayer) player, entity, pos);

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.sidedSuccess(false);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            GlobalPos masterGlobal = SteamTurbogeneratorBlockEntity.getMasterPos(level, pos);
            if (masterGlobal != null && masterGlobal.dimension().equals(level.dimension())) {
                if (level.getBlockEntity(masterGlobal.pos()) instanceof SteamTurbogeneratorBlockEntity turbine) {
                    turbine.invalidateStructure();
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
