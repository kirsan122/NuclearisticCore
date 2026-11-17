package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.GeneratorBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCMenus;
import kirsan122.nuclearisticcore.common.inventory.slot.EnergySlotItemHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class GeneratorMenu extends UniversalMenu<GeneratorBlockEntity> {
    public GeneratorMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof GeneratorBlockEntity tile
                        ? tile
                        : new GeneratorBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );
    }

    public GeneratorMenu(int id, Inventory inv, GeneratorBlockEntity entity, ContainerData data) {
        super(NCMenus.GENERATOR_MENU.get(), id, entity, data);

        IItemHandler handler = getBlockEntity().getItemHandler();

        this.addSlot(new SlotItemHandler(handler, 0, 37, 35));
        this.addSlot(new EnergySlotItemHandler(handler, 1, 112, 35));

        UniversalMenu.layoutPlayerInventory(inv, 8, 84, this::addSlot);
    }

    public boolean isBurning() { return this.data.get(2) > 0; }

    public int getBurnScaled() {
        int litTime = this.data.get(0);
        int maxLitTime = this.data.get(1);

        if (litTime <= 0) return 0;


        int scaled = (int)((float)litTime * 14 / maxLitTime);


        return Math.max(scaled, 2);

    }

    public int getEnergyScaled() {
        int energy = getEnergy();
        return energy > 0 ? (energy * 50 / 5000) : 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.GENERATOR.get());
    }
}