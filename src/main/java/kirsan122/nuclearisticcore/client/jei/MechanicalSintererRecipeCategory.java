package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.common.recipe.SinteringRecipe;
import kirsan122.nuclearisticcore.common.util.JeiUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class MechanicalSintererRecipeCategory extends UniversalRecipeCategory<SinteringRecipe> {
    private final IDrawableAnimated arrow;

    public MechanicalSintererRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, SinteringRecipe.class, "sintering", "textures/gui/mechanical_sinterer_gui.png", 8, 11, 161, 60);

        IDrawableStatic staticArrow = helper.createDrawable(TEXTURE, 176, 0, 34, 11);
        this.arrow = helper.createAnimatedDrawable(staticArrow, 200, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SinteringRecipe recipe, IFocusGroup focuses) {
        JeiUtils.addSizedInputSlot(builder, recipe.baseInput(), 45, 24);
        JeiUtils.addSizedInputSlot(builder, recipe.infusorInput(), 24, 24);

        builder.addSlot(RecipeIngredientRole.OUTPUT, 105, 24)
                .addItemStack(recipe.result());
    }

    @Override
    public void draw(SinteringRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        arrow.draw(guiGraphics, 67, 26);
    }
}
