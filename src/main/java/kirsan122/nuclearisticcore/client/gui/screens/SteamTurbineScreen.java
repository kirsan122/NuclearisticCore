package kirsan122.nuclearisticcore.client.gui.screens;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.common.inventory.SteamTurbineMenu;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import kirsan122.nuclearisticcore.network.NCPacketHandler;
import kirsan122.nuclearisticcore.network.packet.SyncSteamTurbineBladesPacket;
import kirsan122.nuclearisticcore.network.packet.SyncSteamTurbineSteamPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

/**
 * Created by kirsan122,
 * Data: 13.12.2026,
 * Time: 16:40
 */
public class SteamTurbineScreen extends AbstractContainerScreen<SteamTurbineMenu> {
    private EditBox steamInput;
    private ImageButton button;

    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/steam_turbine.png");

    public SteamTurbineScreen(SteamTurbineMenu menu, Inventory inv, Component c) {
        super(menu, inv, c);
        imageWidth = 194;
        imageHeight = 179;
    }

    @Override
    protected void init() {
        super.init();

        steamInput = new EditBox(font, leftPos + 113, topPos + 47, 35, 12, Component.empty());
        steamInput.setTextColor(0xFFFFFF);
        steamInput.setFilter(text -> {
            if (text.isEmpty()) return true;
            if (!text.matches("\\d+")) return false;
            try {
                int val = Integer.parseInt(text);
                return val <= menu.getBlockEntity().getMaxSteamPerTick();
            } catch (NumberFormatException e) {
                return false;
            }
        });
        button = new ImageButton(
                leftPos + 84, topPos + 37,
                18, 12,
                194, 0,
                0,
                TEXTURE,
                256, 256,
                btn -> {
                    NCPacketHandler.sendToServer(new SyncSteamTurbineBladesPacket(menu.getBlockEntity().getBlockPos()));
                }
        );

        addRenderableWidget(steamInput);
        addRenderableWidget(button);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        button.active = menu.getBlockEntity().getBladesCount() > 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!steamInput.isMouseOver(mouseX, mouseY)) {
            steamInput.setFocused(false);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }


    @Override
    public boolean keyPressed(int keyCode, int s, int m) {
        if (!steamInput.isFocused()) return super.keyPressed(keyCode, s, m);

        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {

            int v = steamInput.getValue().isEmpty() ? 0 : Integer.parseInt(steamInput.getValue());
            NCPacketHandler.sendToServer(new SyncSteamTurbineSteamPacket(menu.getBlockEntity().getBlockPos(), v));
            steamInput.setFocused(false);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }

        return steamInput.keyPressed(keyCode, s, m);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        UniversalScreen.bg(graphics, TEXTURE, this);

        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(0), leftPos + 8, topPos + 17, 16, 52);
        RenderUtils.drawFluid(graphics, this, s -> menu.getBlockEntity().getTankCapability(1), leftPos + 50, topPos + 17, 16, 52);

        graphics.blit(TEXTURE, leftPos + 8, topPos + 21, 194, 17, 7, 41);
        graphics.blit(TEXTURE, leftPos + 50, topPos + 21, 194, 17, 7, 41);

        RenderUtils.drawEnergyLine(graphics, this, s -> menu.getScaledEnergy(), 181, 18);
    }


    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, delta);
        renderTooltip(graphics, mouseX, mouseY);

        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(0), mouseX, mouseY, new GuiData.TankParameters(7, 16, 24, 69));
        RenderUtils.drawFluidTooltip(graphics, font, this, s -> menu.getBlockEntity().getTankCapability(1), mouseX, mouseY, new GuiData.TankParameters(49, 16, 66, 69));

        if (mouseX >= leftPos + 180 && mouseX <= leftPos + 186 && mouseY >= topPos + 17 && mouseY <= topPos + 68) {
            String energyText = menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE";
            graphics.renderComponentTooltip(font, java.util.List.of(Component.literal(energyText)), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth / 2) - (font.width(title) / 2), titleLabelY, 4210752, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);

        graphics.drawString(font, Component.translatable("tooltip.nuclearisticcore.steam_turbine.blades_count").append(": " + menu.getBlockEntity().getBladesCount()), 112, 19, 0xFFFFFF, false);
        graphics.drawString(font, Component.literal("Energy Per Tick: ").append(String.valueOf(menu.getBlockEntity().getEnergyPerTick())), 112, 28, 0xFFFFFF, false);
        graphics.drawString(font, Component.literal("Steam Per Tick: ").append(String.valueOf(menu.getBlockEntity().getSteamPerTick())), 112, 37, 0xFFFFFF, false);
        graphics.drawString(font, Component.literal("Max Steam Tick: ").append(String.valueOf(menu.getBlockEntity().getMaxSteamPerTick())), 112, 61, 0xFFFFFF, false);
    }
}