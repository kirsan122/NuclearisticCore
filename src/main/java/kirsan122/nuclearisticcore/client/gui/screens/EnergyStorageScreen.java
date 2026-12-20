package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.inventory.EnergyStorageMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Created by kirsan122,
 * Data: 18.12.2026,
 * Time: 13:20
 */
public class EnergyStorageScreen extends UniversalScreen<EnergyStorageMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/energy_storage_gui.png");

    public EnergyStorageScreen(EnergyStorageMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        bg(graphics, TEXTURE, this);

        int scaledEnergy = menu.getScaledEnergy();
        graphics.blit(TEXTURE, leftPos + 64, topPos + 21 + 50 - scaledEnergy, 176, 50 - scaledEnergy, 48, scaledEnergy);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        RenderUtils.drawEnergyTooltip(graphics, 63, 112, 20, 71, font, menu, leftPos, topPos, mouseX, mouseY);
    }
}
