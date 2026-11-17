package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.inventory.ChemicalMixerMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class ChemicalMixerScreen extends UniversalScreen<ChemicalMixerMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/chemical_mixer_gui.png");

    public ChemicalMixerScreen(ChemicalMixerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 190;
        this.imageHeight = 180;
        this.inventoryLabelX = 14;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int x = leftPos;
        int y = topPos;

        graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        if (menu.isCrafting()) {
            graphics.blit(TEXTURE, x + 67, y + 42, 190, 0, menu.getScaledProgress(54), 18);
        }

        RenderUtils.drawEnergyLine(graphics, this, screen -> menu.getScaledEnergy(), 176, 24);

        RenderUtils.drawFluid(graphics, this, screen -> menu.getBlockEntity().getTankCapability(0), 0, x + 32, y + 16, 16, 34);
        RenderUtils.drawFluid(graphics, this, screen -> menu.getBlockEntity().getTankCapability(1), 1, x + 50, y + 16, 16, 34);
        RenderUtils.drawFluid(graphics, this, screen -> menu.getBlockEntity().getTankCapability(2), 2, x + 122, y + 16, 16, 34);

        graphics.blit(GuiData.DIVISIONS_3, x + 32, y + 16, 0, 0, 16, 34, 16, 34);
        graphics.blit(GuiData.DIVISIONS_3, x + 50, y + 16, 0, 0, 16, 34, 16, 34);
        graphics.blit(GuiData.DIVISIONS_3, x + 122, y + 16, 0, 0, 16, 34, 16, 34);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int x = leftPos;
        int y = topPos;

        RenderUtils.drawFluidTooltip(graphics, font, this, screen -> menu.getBlockEntity().getTankCapability(0), mouseX, mouseY, new GuiData.TankParameters(31, 15, 48, 50));
        RenderUtils.drawFluidTooltip(graphics, font, this, screen -> menu.getBlockEntity().getTankCapability(1), mouseX, mouseY, new GuiData.TankParameters(49, 15, 66, 50));
        RenderUtils.drawFluidTooltip(graphics, font, this, screen -> menu.getBlockEntity().getTankCapability(2), mouseX, mouseY, new GuiData.TankParameters(121, 15, 138, 50));

        RenderUtils.drawEnergyTooltip(graphics, 175, 181, 23, 74, font, menu, x, y, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth / 2) - (font.width(title) / 2), titleLabelY, 4210752, false);
    }
}