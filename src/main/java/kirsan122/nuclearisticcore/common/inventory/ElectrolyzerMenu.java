package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.ElectrolyzerBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCMenus;
import kirsan122.nuclearisticcore.common.inventory.slot.EnergySlotItemHandler;
import kirsan122.nuclearisticcore.common.inventory.slot.FluidSlotItemHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;

public class ElectrolyzerMenu extends UniversalMenu<ElectrolyzerBlockEntity> implements BlockEntityGetter<ElectrolyzerBlockEntity> {
    public ElectrolyzerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof ElectrolyzerBlockEntity tile
                        ? tile
                        : new ElectrolyzerBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );    }

    public ElectrolyzerMenu(int containerId, Inventory inv, ElectrolyzerBlockEntity entity, ContainerData data) {
        super(NCMenus.ELECTROLYZER_MENU.get(), containerId, entity, data);

        IItemHandler handler = this.blockEntity.getItemHandler();

        this.addSlot(new FluidSlotItemHandler(handler, 0, 8, 63));
        this.addSlot(new FluidSlotItemHandler(handler, 1, 80, 63));
        this.addSlot(new FluidSlotItemHandler(handler, 2, 116, 63));
        this.addSlot(new EnergySlotItemHandler(handler, 3, 152, 63));

        layoutPlayerInventory(inv, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.ELECTROLYZER.get());
    }
}
