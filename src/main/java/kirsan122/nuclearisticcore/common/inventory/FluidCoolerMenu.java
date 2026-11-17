package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.FluidCoolerBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class FluidCoolerMenu extends UniversalMenu<FluidCoolerBlockEntity> implements IFluidScreenRender<FluidCoolerBlockEntity> {
    public FluidCoolerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof FluidCoolerBlockEntity tile
                        ? tile
                        : new FluidCoolerBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );    }

    public FluidCoolerMenu(int containerId, Inventory inv, FluidCoolerBlockEntity entity, ContainerData data) {
        super(NCMenus.FLUID_COOLER_MENU.get(), containerId, entity, data);

        IItemHandler handler = this.blockEntity.getItemHandler();

        this.addSlot(new FluidSlotItemHandler(handler, 0, 32, 18));
        this.addSlot(new FluidSlotItemHandler(handler, 1, 32, 54));
        this.addSlot(new FluidSlotItemHandler(handler, 2, 128, 18));
        this.addSlot(new FluidSlotItemHandler(handler, 3, 128, 54));
        this.addSlot(new EnergySlotItemHandler(handler, 4, 156, 36));

        layoutPlayerInventory(inv, 14, 84, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.FLUID_COOLER.get());
    }
}
