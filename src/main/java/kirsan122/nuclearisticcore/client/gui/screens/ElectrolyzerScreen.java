package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.inventory.ElectrolyzerMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class ElectrolyzerScreen extends UniversalScreen<ElectrolyzerMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/electrolyzer_gui.png");

    public ElectrolyzerScreen(ElectrolyzerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int x = leftPos;
        int y = topPos;

        bg(graphics, TEXTURE, this);

        RenderUtils.drawEnergyLine(graphics, this, screen -> menu.getScaledEnergy(), 158, 10);

        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(0), x + 8, y + 13, 16, 45);
        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(1), x + 80, y + 13, 16, 45);
        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(2), x + 116, y + 13, 16, 45);

        RenderUtils.drawTankDivisions(graphics, x + 8, y + 13);
        RenderUtils.drawTankDivisions(graphics, x + 80, y + 13);
        RenderUtils.drawTankDivisions(graphics, x + 116, y + 13);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        int x = leftPos;
        int y = topPos;

        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(0), mouseX, mouseY, new GuiData.TankParameters(7, 12, 24, 58));
        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(1), mouseX, mouseY, new GuiData.TankParameters(79, 12, 96, 58));
        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(2), mouseX, mouseY, new GuiData.TankParameters(115, 12, 132, 58));

        RenderUtils.drawEnergyTooltip(graphics, 157, 163, 9, 60, font, menu, x, y, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth / 2) - (font.width(title) / 2), titleLabelY - 2, 4210752, false);
    }
}
