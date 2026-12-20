package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.OxidationChamberBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCMenus;
import kirsan122.nuclearisticcore.common.inventory.slot.EnergySlotItemHandler;
import kirsan122.nuclearisticcore.common.inventory.slot.FluidSlotItemHandler;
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
 * Data: 30.11.2026,
 * Time: 16:42
 */
public class OxidationChamberMenu extends UniversalMenu<OxidationChamberBlockEntity> {
    public OxidationChamberMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof OxidationChamberBlockEntity tile
                        ? tile
                        : new OxidationChamberBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );
    }

    public OxidationChamberMenu(int containerId, Inventory inv, OxidationChamberBlockEntity entity, ContainerData data) {
        super(NCMenus.OXIDATION_CHAMBER_MENU.get(), containerId, entity, data);

        IItemHandler handler = blockEntity.getItemHandler();

        this.addSlot(new SlotItemHandler(handler, 0, 62, 30));
        this.addSlot(new ResultSlotItemHandler(handler, 1, 106, 30));
        this.addSlot(new FluidSlotItemHandler(handler, 2, 21, 11));
        this.addSlot(new FluidSlotItemHandler(handler, 3, 21, 47));
        this.addSlot(new EnergySlotItemHandler(handler, 4, 145, 30));

        layoutPlayerInventory(inv, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.OXIDATION_CHAMBER.get());
    }
}
