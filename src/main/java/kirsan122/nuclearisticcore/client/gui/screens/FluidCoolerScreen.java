package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.inventory.FluidCoolerMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class FluidCoolerScreen extends UniversalScreen<FluidCoolerMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/fluid_cooler_gui.png");

    public FluidCoolerScreen(FluidCoolerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 190;
        this.imageHeight = 166;
        this.inventoryLabelX = 14;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int x = leftPos;
        int y = topPos;

        bg(graphics, TEXTURE, this);

        if (menu.isCrafting()) {
            graphics.blit(TEXTURE, x + 75, y + 38, 190, 0, menu.getScaledProgress(26), 20);
        }

        RenderUtils.drawEnergyLine(graphics, this, screen -> menu.getScaledEnergy(), 176, 18);

        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(0), x + 53, y + 18, 16, 52);
        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(1), x + 107, y + 18, 16, 52);

        RenderUtils.drawTankDivisions(graphics, x + 53, y + 21);
        RenderUtils.drawTankDivisions(graphics, x + 107, y + 21);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(0), mouseX, mouseY, new GuiData.TankParameters(52, 17, 69, 70));
        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(1), mouseX, mouseY, new GuiData.TankParameters(106, 17, 123, 70));

        RenderUtils.drawEnergyTooltip(graphics, 175, 181, 17, 68, font, menu, leftPos, topPos, mouseX, mouseY);
    }
}
