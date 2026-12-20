package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.inventory.SolderingBenchMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Created by kirsan122,
 * Data: 04.12.2026,
 * Time: 19:04
 */
public class SolderingBenchScreen extends UniversalScreen<SolderingBenchMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/soldering_bench_gui.png");

    public SolderingBenchScreen(SolderingBenchMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        int x = leftPos;
        int y = topPos;

        bg(graphics, TEXTURE, this);

        if (menu.isCrafting()) {
            graphics.blit(TEXTURE, x + 80, y + 37, 176, 0, menu.getScaledProgress(30), 16);
        }

        RenderUtils.drawEnergyLine(graphics, this, s -> menu.getScaledEnergy());
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        RenderUtils.drawEnergyTooltip(graphics, font, menu, leftPos, topPos, mouseX, mouseY);
    }
}

