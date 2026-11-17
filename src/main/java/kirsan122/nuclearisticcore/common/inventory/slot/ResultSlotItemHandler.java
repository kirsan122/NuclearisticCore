package kirsan122.nuclearisticcore.common.inventory.slot;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Created by kirsan122,
 * Data: 17.11.2026,
 * Time: 16:04
 */
public class ResultSlotItemHandler extends SlotItemHandler {

    public ResultSlotItemHandler(IItemHandler handler, int index, int x, int y) {
        super(handler, index, x, y);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return false;
    }
}
