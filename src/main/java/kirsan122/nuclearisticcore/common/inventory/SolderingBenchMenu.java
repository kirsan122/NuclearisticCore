package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.SolderingBenchBlockEntity;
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
 * Data: 04.12.2026,
 * Time: 19:00
 */
public class SolderingBenchMenu extends UniversalMenu<SolderingBenchBlockEntity> {
    public SolderingBenchMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof SolderingBenchBlockEntity tile
                        ? tile
                        : new SolderingBenchBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );
    }

    public SolderingBenchMenu(int containerId, Inventory inv, SolderingBenchBlockEntity entity, ContainerData data) {
        super(NCMenus.SOLDERING_BENCH_MENU.get(), containerId, entity, data);

        IItemHandler handler = blockEntity.getItemHandler();

        this.addSlot(new SlotItemHandler(handler, 0, 44, 25));
        this.addSlot(new SlotItemHandler(handler, 1, 62, 25));
        this.addSlot(new SlotItemHandler(handler, 2, 44, 43));
        this.addSlot(new SlotItemHandler(handler, 3, 62, 43));
        this.addSlot(new SlotItemHandler(handler, 4, 116, 59));
        this.addSlot(new ResultSlotItemHandler(handler, 5, 116, 35));
        this.addSlot(new EnergySlotItemHandler(handler, 6, 142, 35));

        layoutPlayerInventory(inv, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.SOLDERING_BENCH.get());
    }
}
