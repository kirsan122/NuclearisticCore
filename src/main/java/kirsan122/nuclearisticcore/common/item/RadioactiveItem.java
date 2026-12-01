package kirsan122.nuclearisticcore.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RadioactiveItem extends net.minecraft.world.item.Item {
    private final float radiationSpeed;

    public RadioactiveItem(float radiationSpeedPerSec, Properties properties) {
        super(properties);
        this.radiationSpeed = radiationSpeedPerSec;
    }

    public float getRadiationSpeed() {
        return radiationSpeed;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.nuclearisticcore.radioactivity")
                .append(": ").append(String.valueOf(getRadiationSpeed())).append(" ")
                .append(Component.translatable("tooltip.nuclearisticcore.nce_per_second"))
                .withStyle(ChatFormatting.GREEN));
    }
}
