package kirsan122.nuclearisticcore.common.inventory;

import kirsan122.nuclearisticcore.api.IUniversalMenu;
import kirsan122.nuclearisticcore.api.RedstoneModes;
import kirsan122.nuclearisticcore.common.blockEntity.machines.CachedRecipeBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.machines.UniversalBlockEntity;
import kirsan122.nuclearisticcore.common.inventory.slot.DynamicUpgradeSlotItemHandler;
import kirsan122.nuclearisticcore.common.util.NCTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public abstract class UniversalMenu<T extends UniversalBlockEntity> extends AbstractContainerMenu implements IUniversalMenu<T> {

    protected final T blockEntity;
    protected final ContainerData data;
    protected final BlockPos blockPos;
    public boolean isUpgradeTabFullyOpen = false;
    protected final int upgradeSlotsCount; 

    public UniversalMenu(@Nullable MenuType<?> type, int containerId, T entity, ContainerData data) {
        super(type, containerId);
        this.blockEntity = entity;
        this.data = data;
        this.blockPos = entity.getBlockPos();

        this.addDataSlots(data);

        
        if (this.blockEntity.isUpgradable()) {
            this.upgradeSlotsCount = 4;
            IItemHandler upgradeHandler = this.blockEntity.getUpgradeSlots();
            int startX = -58;
            int startY = 28;

            this.addSlot(new DynamicUpgradeSlotItemHandler(upgradeHandler, 0, startX, startY, () -> this.isUpgradeTabFullyOpen));
            this.addSlot(new DynamicUpgradeSlotItemHandler(upgradeHandler, 1, startX + 18, startY, () -> this.isUpgradeTabFullyOpen));
            this.addSlot(new DynamicUpgradeSlotItemHandler(upgradeHandler, 2, startX, startY + 18, () -> this.isUpgradeTabFullyOpen));
            this.addSlot(new DynamicUpgradeSlotItemHandler(upgradeHandler, 3, startX + 18, startY + 18, () -> this.isUpgradeTabFullyOpen));
        } else {
            this.upgradeSlotsCount = 0;
        }
    }

    public static void layoutPlayerInventory(Inventory inv, int x, int y, Consumer<Slot> menu) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                menu.accept(new Slot(inv, j + i * 9 + 9, x + j * 18, y + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            menu.accept(new Slot(inv, i, x + i * 18, y + 58));
        }
    }

    public static void layoutPlayerInventory(Inventory inv, Consumer<Slot> menu) {
        layoutPlayerInventory(inv, 8, 84, menu);
    }

    public static void layoutPlayerInventory(Inventory inv, int y, Consumer<Slot> menu) {
        layoutPlayerInventory(inv, 8, y, menu);
    }

    public int getEnergy() { return data.get(2); }
    public int getMaxEnergy() { return data.get(3); }

    public int getScaledEnergy() {
        int energy = getEnergy();
        int maxEnergy = getMaxEnergy();
        return maxEnergy != 0 && energy != 0 ? (energy * 50) / maxEnergy : 0;
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int id) {
        if (id == 0 && blockEntity.isUpgradable()) {
            isUpgradeTabFullyOpen = !isUpgradeTabFullyOpen;
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    public RedstoneModes getRedstoneMode() {
        if (!blockEntity.isRedstoneConfigurable()) return RedstoneModes.IGNORED;
        return blockEntity.getRedstoneMode();
    }

    public void setUpgradeTabFullyOpen(boolean open) {
        if (this.blockEntity.isUpgradable()) {
            isUpgradeTabFullyOpen = open;
        }
    }

    public boolean isCrafting() { return data.get(0) > 0; }

    public int getScaledProgress(int progressArrowSize) {
        int progress = data.get(0);
        int maxProgress = data.get(1);
        return maxProgress != 0 && progress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    public int getScaledProgress() {
        return getScaledProgress(24);
    }

    @Override
    public T getBlockEntity() { return blockEntity; }
    @Override
    public BlockPos getBlockEntityPos() { return blockPos; }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();

            int machineSlotsCount = 0;
            for (Slot s : slots) {
                if (s.container instanceof net.minecraft.world.entity.player.Inventory) {
                    break;
                }
                machineSlotsCount++;
            }

            if (index < machineSlotsCount) {
                
                if (!moveItemStackTo(stack, machineSlotsCount, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                
                if (stack.is(NCTags.Items.ALL_UPGRADES) && blockEntity.isUpgradable()) {
                    if (isUpgradeTabFullyOpen) {
                        
                        if (moveItemStackTo(stack, 0, 4, false)) {
                            return handleStackMoveCompletion(slot, copy, stack, playerIn);
                        }
                    } else {
                        return ItemStack.EMPTY;
                    }
                }

                boolean moved = false;
                for (int i = upgradeSlotsCount; i < machineSlotsCount; i++) {
                    Slot targetSlot = slots.get(i);
                    if (targetSlot.mayPlace(stack)) {
                        if (moveItemStackTo(stack, i, i + 1, false)) {
                            moved = true;
                            if (stack.isEmpty()) break;
                        }
                    }
                }

                if (!moved) {
                    return ItemStack.EMPTY;
                }
            }

            return handleStackMoveCompletion(slot, copy, stack, playerIn);
        }

        return copy;
    }

    private ItemStack handleStackMoveCompletion(Slot slot, ItemStack copy, ItemStack stack, Player playerIn) {
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(playerIn, stack);
        slot.setChanged();

        if (blockEntity instanceof CachedRecipeBlockEntity cachedBE) {
            cachedBE.markAllRecipesDirty();
        }
        return copy;
    }

}