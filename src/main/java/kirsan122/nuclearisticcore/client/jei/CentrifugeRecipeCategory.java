package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.common.recipe.CentrifugationRecipe;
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

/**
 * Created by kirsan122,
 * Data: 23.11.2026,
 * Time: 19:08
 */
public class CentrifugeRecipeCategory extends UniversalRecipeCategory<CentrifugationRecipe> {
    private final IDrawableAnimated arrow;

    public CentrifugeRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, CentrifugationRecipe.class, "centrifugation", "textures/gui/jei/centrifuge.png", 0, 0, 91, 47);
        IDrawableStatic staticArrow = helper.createDrawable(TEXTURE, 91, 0, 14, 26);
        this.arrow = helper.createAnimatedDrawable(staticArrow, 300, IDrawableAnimated.StartDirection.BOTTOM, false);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CentrifugationRecipe recipe, IFocusGroup focuses) {
        JeiUtils.addSizedInputSlot(builder, recipe.ingredient(), 2, 28);

        builder.addSlot(RecipeIngredientRole.OUTPUT, 55, 10)
                .addItemStack(recipe.results()[0]);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 73, 10)
                .addItemStack(recipe.results()[1]);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 55, 28)
                .addItemStack(recipe.results()[2]);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 73, 28)
                .addItemStack(recipe.results()[3]);
    }

    @Override
    public void draw(CentrifugationRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 29, 13);
    }
}
