package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.inventory.AirCollectorMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class AirCollectorScreen extends UniversalScreen<AirCollectorMenu> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/air_collector_gui.png");

    public AirCollectorScreen(AirCollectorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTicks, mouseX, mouseY);
        int x = leftPos;
        int y = topPos;

        bg(graphics, TEXTURE, this);

        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(), x + 80, y + 17, 16, 52);

        RenderUtils.drawTankDivisions(graphics, x + 80, y + 21);

        RenderUtils.drawEnergyLine(graphics, this, s -> menu.getScaledEnergy());
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        RenderUtils.drawEnergyTooltip(graphics, font, menu, leftPos, topPos, mouseX, mouseY);
        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(), mouseX, mouseY, new GuiData.TankParameters(79, 16, 96, 69));
    }

}
