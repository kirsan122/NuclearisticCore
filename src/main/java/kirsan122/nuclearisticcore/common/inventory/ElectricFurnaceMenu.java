package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.ElectricFurnaceBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ElectricFurnaceMenu extends UniversalMenu<ElectricFurnaceBlockEntity> {
    public ElectricFurnaceMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof ElectricFurnaceBlockEntity tile
                        ? tile
                        : new ElectricFurnaceBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );    }

    public ElectricFurnaceMenu(int containerId, Inventory inv, ElectricFurnaceBlockEntity entity, ContainerData data) {
        super(NCMenus.ELECTRIC_FURNACE_MENU.get(), containerId, entity, data);

        IItemHandler handler = this.blockEntity.getItemHandler();

        this.addSlot(new SlotItemHandler(handler, 0, 56, 17));
        this.addSlot(new EnergySlotItemHandler(handler, 1, 56, 53));
        this.addSlot(new ResultSlotItemHandler(handler, 2, 116, 35));

        layoutPlayerInventory(inv, 8, 84, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.ELECTRIC_FURNACE.get());
    }
}
