package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import kirsan122.nuclearisticcore.common.init.NCItems;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCMenus;
import kirsan122.nuclearisticcore.common.inventory.slot.ResultSlotItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Created by kirsan122,
 * Data: 13.12.2026,
 * Time: 13:00
 */
public class SteamTurbineMenu extends AbstractContainerMenu {
    private final SteamTurbogeneratorBlockEntity blockEntity;
    private final ContainerData data;

    public SteamTurbineMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(3));
    }

    public SteamTurbineMenu(int containerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(NCMenus.STEAM_TURBINE_MENU.get(), containerId);
        this.addDataSlots(data);
        this.data = data;
        this.blockEntity = (SteamTurbogeneratorBlockEntity) entity;

        IItemHandler handler = blockEntity.getItemHandler();

        this.addSlot(new SlotItemHandler(handler, 0, 85, 17) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(NCItems.STEAM_TURBINE_BLADE.get())
                        && getBlockEntity().getBladesCount() < getBlockEntity().getMaxBladesCount();
            }

            @Override
            public int getMaxStackSize(@NotNull ItemStack stack) {
                int spaceLeft = getBlockEntity().getMaxBladesCount() - getBlockEntity().getBladesCount();
                return Math.max(0, spaceLeft);
            }
        });

        this.addSlot(new ResultSlotItemHandler(handler, 1, 85, 53));

        UniversalMenu.layoutPlayerInventory(inv, 17, 97, this::addSlot);
    }

    public SteamTurbogeneratorBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public int getScaledEnergy() {
        int energy = data.get(0);
        int maxEnergy = data.get(1);
        return maxEnergy != 0 && energy != 0 ? (energy * 50) / maxEnergy : 0;
    }

    public int getEnergy() {
        return data.get(0);
    }

    public int getMaxEnergy() {
        return data.get(1);
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level().getBlockState(blockEntity.getBlockPos()).getBlock() != NCMachineBlocks.STEAM_TURBOGENERATOR.get()) {
            return false;
        }
        return player.distanceToSqr(
                blockEntity.getBlockPos().getX() + 0.5,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5
        ) <= 625.0;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player playerIn, int index) {

        ItemStack itemstack = ItemStack.EMPTY;
        net.minecraft.world.inventory.Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack1 = slot.getItem();
            itemstack = itemStack1.copy();
            if (index < 2) {
                if (!moveItemStackTo(itemStack1, 2, 38, false)) return ItemStack.EMPTY;
            } else  {
                if (!moveItemStackTo(itemStack1, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (itemStack1.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return itemstack;
    }
}
