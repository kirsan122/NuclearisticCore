package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.inventory.GeneratorMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class GeneratorScreen extends UniversalScreen<GeneratorMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/generator_gui.png");

    public GeneratorScreen(GeneratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        int x = leftPos;
        int y = topPos;

        bg(graphics, TEXTURE, this);

        RenderUtils.drawEnergyLine(graphics, this, screen -> menu.getEnergyScaled(), 147, 18);

        if (menu.isBurning()) {
            int k = menu.getBurnScaled();

            if (k > 0) {
                graphics.blit(TEXTURE, x + 56, y + 36 + (14 - k), 176, 14 - k, 14, k);
            }
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        RenderUtils.drawEnergyTooltip(graphics, 146, 152, 17, 68, font, menu, leftPos, topPos, mouseX, mouseY);
    }
}

