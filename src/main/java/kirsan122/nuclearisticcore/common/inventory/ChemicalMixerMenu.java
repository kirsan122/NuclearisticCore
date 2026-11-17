package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.ChemicalMixerBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ChemicalMixerMenu extends UniversalMenu<ChemicalMixerBlockEntity> implements IFluidScreenRender<ChemicalMixerBlockEntity> {

    public ChemicalMixerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                inv.player.level().getBlockEntity(extraData.readBlockPos()) instanceof ChemicalMixerBlockEntity tile
                        ? tile
                        : new ChemicalMixerBlockEntity(extraData.readBlockPos(), inv.player.level().getBlockState(extraData.readBlockPos())),
                new SimpleContainerData(4)
        );    }

    public ChemicalMixerMenu(int containerId, Inventory inv, ChemicalMixerBlockEntity entity, ContainerData data) {
        super(NCMenus.CHEMICAL_MIXER_MENU.get(), containerId, entity, data);

        IItemHandler handler = this.blockEntity.getItemHandler();

        this.addSlot(new FluidSlotItemHandler(handler, 0, 32, 54));
        this.addSlot(new FluidSlotItemHandler(handler, 1, 50, 54));
        this.addSlot(new FluidSlotItemHandler(handler, 2, 122, 54));
        this.addSlot(new SlotItemHandler(handler, 3, 32, 72));
        this.addSlot(new ResultSlotItemHandler(handler, 4, 122, 72));
        this.addSlot(new EnergySlotItemHandler(handler, 5, 156, 42));

        layoutPlayerInventory(inv, 14, 98, this::addSlot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player, NCMachineBlocks.CHEMICAL_MIXER.get());
    }
}