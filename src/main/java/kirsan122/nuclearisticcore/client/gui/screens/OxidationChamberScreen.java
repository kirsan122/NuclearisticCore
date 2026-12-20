package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.inventory.OxidationChamberMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Created by kirsan122,
 * Data: 30.11.2026,
 * Time: 16:42
 */
public class OxidationChamberScreen extends UniversalScreen<OxidationChamberMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/oxidation_chamber_gui.png");

    public OxidationChamberScreen(OxidationChamberMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.titleLabelY = 2;
        this.titleLabelX = 5;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        int x = leftPos;
        int y = topPos;

        bg(graphics, TEXTURE, this);

        if (menu.isCrafting()) {
            graphics.blit(TEXTURE, x + 80, y + 33, 176, 0, menu.getScaledProgress(22), 8);
        }
        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(), x + 41, y + 11, 16, 52);
        graphics.blit(TEXTURE, x + 41, y + 17, 176, 8, 7, 41);
        RenderUtils.drawEnergyLine(graphics, this, s -> menu.getScaledEnergy(), 165, 13);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(), mouseX, mouseY, new GuiData.TankParameters(40, 10, 57, 63));
        RenderUtils.drawEnergyTooltip(graphics, 164, 170, 12, 63, font, menu, leftPos, topPos, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth / 2) - (font.width(title) / 2), titleLabelY, 2631720, false);
    }
}

