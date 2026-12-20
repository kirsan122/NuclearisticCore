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
 * Data: 12.12.2026,
 * Time: 16:57
 */
public abstract class BaseSteamTurbineCasingBlock extends BaseEntityBlock {
    public BaseSteamTurbineCasingBlock(Properties props) {
        super(props);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean p_60519_) {
        if (state.is(newState.getBlock())) return;

        if (level.getBlockEntity(pos) instanceof SteamValveBlockEntity blockEntity && blockEntity.getMasterPos() != null) {
            var masterPos = blockEntity.getMasterPos();
            if (level.getBlockEntity(masterPos) instanceof SteamTurbogeneratorBlockEntity entity) {
                entity.invalidateStructure();
                masterPos = null;
            }
        }

        super.onRemove(state, level, pos, newState, p_60519_);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
        GlobalPos masterGlobal = SteamTurbogeneratorBlockEntity.getMasterPos(level, pos);

        if (masterGlobal == null || !masterGlobal.dimension().equals(level.dimension())) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (level.getBlockEntity(masterGlobal.pos()) instanceof SteamTurbogeneratorBlockEntity turbine) {
            NetworkHooks.openScreen((ServerPlayer) player, turbine, masterGlobal.pos());
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }

}
