package kirsan122.nuclearisticcore.common.inventory.slot;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Created by kirsan122,
 * Data: 17.11.2026,
 * Time: 16:07
 */
public class FluidSlotItemHandler extends SlotItemHandler {

    public FluidSlotItemHandler(IItemHandler handler, int index, int x, int y) {
        super(handler, index, x, y);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return FluidUtil.getFluidHandler(stack).isPresent();
    }
}
