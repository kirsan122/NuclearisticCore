package kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine;

import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Created by kirsan122,
 * Data: 11.12.2026,
 * Time: 16:07
 */
public class SteamTurbineCasingBlock extends BaseSteamTurbineCasingBlock {
    public SteamTurbineCasingBlock(Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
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
