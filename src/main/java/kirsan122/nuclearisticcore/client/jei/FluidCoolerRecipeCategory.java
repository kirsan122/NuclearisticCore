package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.client.gui.screens.FluidCoolerScreen;
import kirsan122.nuclearisticcore.common.blockEntity.machines.FluidCoolerBlockEntity;
import kirsan122.nuclearisticcore.common.recipe.FluidCoolingRecipe;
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

public class FluidCoolerRecipeCategory extends UniversalRecipeCategory<FluidCoolingRecipe> {
    public FluidCoolerRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, FluidCoolingRecipe.class, "fluid_cooling", "textures/gui/fluid_cooler_gui.png", 50, 15, 76, 58);
    }

    @Override
    public void draw(FluidCoolingRecipe recipe, IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        RenderUtils.drawTankDivisions(graphics, 3, 6);
        RenderUtils.drawTankDivisions(graphics, 57, 6);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FluidCoolingRecipe recipe, IFocusGroup focuses) {

        builder.addSlot(RecipeIngredientRole.INPUT, 3, 3)
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.inputFluid())
                .setFluidRenderer(recipe.inputFluid().getAmount(), false, 16, 52);

        FluidStack output = recipe.outputFluid();
        if (output != null && !output.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 57, 3)
                    .addIngredient(ForgeTypes.FLUID_STACK, output)
                    .setFluidRenderer(output.getAmount(), false, 16, 52);

        }
    }

    public static class GuiHandler implements IGuiContainerHandler<FluidCoolerScreen> {

        @Override
        public @NotNull Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(FluidCoolerScreen screen, double mouseX, double mouseY) {
            FluidCoolerBlockEntity blockEntity = screen.getMenu().getBlockEntity();


            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();

            if (JeiUtils.isMouseOver(mouseX, mouseY, 53, 18, 68, 69)) {
                return JeiUtils.func_111(blockEntity, be -> be.getTankCapability(0), 0, guiLeft, guiTop, 53, 18, 52);
            }

            if (JeiUtils.isMouseOver(mouseX, mouseY, 107, 18, 122, 69)) {
                return JeiUtils.func_111(blockEntity, be -> be.getTankCapability(1), 1, guiLeft, guiTop, 107, 18, 52);
            }

            return Optional.empty();
        }
    }
}
