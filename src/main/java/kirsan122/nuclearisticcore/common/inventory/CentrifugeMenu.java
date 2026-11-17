package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.CentrifugeBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCMenus;
import kirsan122.nuclearisticcore.common.inventory.slot.EnergySlotItemHandler;
import kirsan122.nuclearisticcore.common.inventory.slot.ResultSlotItemHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Created by kirsan122,
 * Data: 17.11.2026,
 * Time: 15:57
 */
public class CentrifugeMenu extends UniversalMenu<CentrifugeBlockEntity> {

    public CentrifugeMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof CentrifugeBlockEntity tile
                        ? tile
                        : new CentrifugeBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );
    }

    public CentrifugeMenu(int containerId, Inventory inv, CentrifugeBlockEntity entity, ContainerData data) {
        super(NCMenus.CRUSHER_MENU.get(), containerId, entity, data);

        IItemHandler handler = blockEntity.getItemHandler();

        this.addSlot(new SlotItemHandler(handler, 0, 44, 44));
        this.addSlot(new ResultSlotItemHandler(handler, 1, 97, 26));
        this.addSlot(new ResultSlotItemHandler(handler, 2, 115, 26));
        this.addSlot(new ResultSlotItemHandler(handler, 3, 97, 44));
        this.addSlot(new ResultSlotItemHandler(handler, 4, 115, 44));
        this.addSlot(new EnergySlotItemHandler(handler, 5, 145, 33));

        layoutPlayerInventory(inv, 8, 84, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.CENTRIFUGE.get());
    }
}
