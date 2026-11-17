package kirsan122.nuclearisticcore.client.gui;

import kirsan122.nuclearisticcore.NuclearisticCore;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Global texture and positioning constants for the side and upgrade panels.
 */
public final class GuiData {
    private GuiData() {
    }

    /**
     * Textures used by other classes
     */
    public static final ResourceLocation CONFIG_BUTTON_TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/buttons_and_panels/gui_config_button.png");
    public static final ResourceLocation CONFIG_PANEL_TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/buttons_and_panels/gui_config_panel.png");

    public static final ResourceLocation REDSTONE_MODES_TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/buttons_and_panels/gui_redstone_modes.png");

    public static final ResourceLocation UPGRADE_BUTTON_TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/buttons_and_panels/gui_upgrade_button.png");
    public static final ResourceLocation UPGRADE_PANEL_TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/buttons_and_panels/gui_upgrade_panel.png");

    public static final ResourceLocation ENERGY_LINE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/energy_line.png");
    public static final ResourceLocation FLUID_TANK_DIVISIONS = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/fluid_tank_divisions.png");
    public static final ResourceLocation DISTILLATION_DIVISIONS = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/distillation_divisions.png");
    public static final ResourceLocation ELECTROLYZER_DIVISIONS = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/electrolyzer_divisions.png");
    public static final ResourceLocation DIVISIONS_3 = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/elements/divisions_3.png");
    /**
     * Special variables controlling the width, height, and dimensions of buttons and configuration and upgrade panels.
     */
    public static final int PANELS_OFFSET = 4;
    public static final int UPGRADE_AND_CONFIG_BUTTONS_OFFSET = 88;
    public static final int UPGRADE_AND_CONFIG_PANELS_WH = 82;
    public static final int ALL_CONFIG_BUTTONS_W = 25;
    public static final int ALL_CONFIG_BUTTONS_H = 26;
    /**
     * Button mapping coordinates (18x18 pixels) relative to the config panel corner.
     * Ordered exactly by Minecraft's Direction.values(): DOWN, UP, NORTH, SOUTH, WEST, EAST.
     */
    public static final int[][] BUTTON_OFFSETS = {
            {32, 51},
            {32, 13},
            {32, 32},
            {13, 51},
            {51, 32},
            {13, 32}

    };
    /**
     * Names of the parties.
     */
    public static final String[] SIDE_NAMES = {
            "tooltip.nuclearisticcore.side.down",
            "tooltip.nuclearisticcore.side.up",
            "tooltip.nuclearisticcore.side.front",
            "tooltip.nuclearisticcore.side.behind",
            "tooltip.nuclearisticcore.side.right",
            "tooltip.nuclearisticcore.side.left"
    };

    public static Direction getRelativeSide(Direction facing, Direction worldSide) {
        if (worldSide == null || worldSide.getAxis().isVertical() || facing == null) {
            return worldSide;
        }

        return switch (facing) {
            case SOUTH -> worldSide.getOpposite();
            case WEST -> worldSide.getClockWise();
            case EAST -> worldSide.getCounterClockWise();
            default -> worldSide;
        };
    }

    public static class Holder {
        public boolean value;
        public Holder(boolean value) { this.value = value; }
    }

    public record TankParameters(int startX, int startY, int endX, int endY) {}
}
