package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.client.gui.screens.ElectrolyzerScreen;
import kirsan122.nuclearisticcore.common.blockEntity.machines.ElectrolyzerBlockEntity;
import kirsan122.nuclearisticcore.common.recipe.ElectrolysisRecipe;
import kirsan122.nuclearisticcore.common.util.JeiUtils;
import kirsan122.nuclearisticcore.common.util.RenderUtils;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IClickableIngredient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class ElectrolyzerRecipeCategory extends UniversalRecipeCategory<ElectrolysisRecipe> {
    public ElectrolyzerRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, ElectrolysisRecipe.class, "electrolysis", "textures/gui/electrolyzer_gui.png", 4, 4, 168, 76);
    }

    @Override
    public void draw(ElectrolysisRecipe recipe, IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.blit(GuiData.ELECTROLYZER_DIVISIONS, 4, 9, 0, 0, 16, 45, 16, 45);

        FluidStack[] outputs = recipe.outputFluids();
        for (int i = 0; i < 2; i++) {
            if (outputs[i] != null && !outputs[i].isEmpty()) {
                int tankX = 76 + (i * 36);
                RenderUtils.drawTankDivisions(graphics, tankX, 9);
            }
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ElectrolysisRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 4, 9)
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.inputFluid())
                .setFluidRenderer(recipe.inputFluid().getAmount(), false, 16, 45);

        FluidStack[] outputs = recipe.outputFluids();
        for (int i = 0; i < 2; i++) {
            if (outputs[i] != null && !outputs[i].isEmpty()) {

                int tankX = 76 + (i * 36);
                builder.addSlot(RecipeIngredientRole.OUTPUT, tankX, 9)
                        .addIngredient(ForgeTypes.FLUID_STACK, outputs[i])
                        .setFluidRenderer(recipe.outputFluids()[i].getAmount(), false, 16, 45);
            }
        }
    }

    public static class GuiHandler implements IGuiContainerHandler<ElectrolyzerScreen> {

        @Override
        public @NotNull Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(ElectrolyzerScreen screen, double mouseX, double mouseY) {
            ElectrolyzerBlockEntity blockEntity = screen.getMenu().getBlockEntity();

            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();

            if (JeiUtils.isMouseOver(mouseX, mouseY, 8, 13, 23, 57)) {
                return JeiUtils.func_111(blockEntity, be -> be.getTankCapability(0), 0, guiLeft, guiTop, 8, 13, 45);
            }

            if (JeiUtils.isMouseOver(mouseX, mouseY, 80, 13, 95, 37)) {
                return JeiUtils.func_111(blockEntity, be -> be.getTankCapability(1), 1, guiLeft, guiTop, 80, 13, 45);
            }

            if (JeiUtils.isMouseOver(mouseX, mouseY, 116, 13, 131, 57)) {
                return JeiUtils.func_111(blockEntity, be -> be.getTankCapability(2), 2, guiLeft, guiTop, 116, 13, 45);
            }

            return Optional.empty();
        }
    }
}