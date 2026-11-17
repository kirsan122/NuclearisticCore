package kirsan122.nuclearisticcore.common.entity.hevea;


import kirsan122.nuclearisticcore.common.init.NCItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class HeveaBoatEntity extends Boat {
    public HeveaBoatEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    public Item getDropItem() {
        return NCItems.HEVEA_BOAT.get();
    }
}
