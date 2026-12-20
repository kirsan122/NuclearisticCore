package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.EnergyStorageBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCMenus;
import kirsan122.nuclearisticcore.common.inventory.slot.EnergySlotItemHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.items.IItemHandler;

import java.util.Set;

/**
 * Created by kirsan122,
 * Data: 17.12.2026,
 * Time: 14:45
 */
public class EnergyStorageMenu extends UniversalMenu<EnergyStorageBlockEntity> {
    private final Set<Block> validBlocks = Set.of(NCMachineBlocks.ENERGY_STORAGE.get());

    public EnergyStorageMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof EnergyStorageBlockEntity tile
                        ? tile
                        : new EnergyStorageBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );
    }

    public EnergyStorageMenu(int containerId, Inventory inv, EnergyStorageBlockEntity entity, ContainerData data) {
        super(NCMenus.ENERGY_STORAGE_MENU.get(), containerId, entity, data);

        IItemHandler handler = blockEntity.getItemHandler();

        this.addSlot(new EnergySlotItemHandler(handler, 0, 38, 38));
        this.addSlot(new EnergySlotItemHandler(handler, 1, 122, 38));

        layoutPlayerInventory(inv, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()).evaluate((level, pos) -> {
            if (!validBlocks.contains(level.getBlockState(pos).getBlock())) {
                return false;
            }
            return player.distanceToSqr((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D) <= 64.0D;
        }, true);
    }
}
