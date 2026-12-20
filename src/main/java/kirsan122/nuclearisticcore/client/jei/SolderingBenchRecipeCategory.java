package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.common.recipe.SolderingRecipe;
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
 * Data: 06.12.2026,
 * Time: 14:01
 */
public class SolderingBenchRecipeCategory extends UniversalRecipeCategory<SolderingRecipe> {
    private final IDrawableAnimated arrow;

    public SolderingBenchRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, SolderingRecipe.class, "soldering", "textures/gui/soldering_bench_gui.png", 36, 17, 104, 63);

        IDrawableStatic staticArrow = helper.createDrawable(TEXTURE, 176, 0, 30, 9);
        this.arrow = helper.createAnimatedDrawable(staticArrow, 200, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SolderingRecipe recipe, IFocusGroup focuses) {
        JeiUtils.addSizedInputSlot(builder, recipe.ingredients()[0], 8, 8);
        JeiUtils.addSizedInputSlot(builder, recipe.ingredients()[1], 26, 8);
        JeiUtils.addSizedInputSlot(builder, recipe.ingredients()[2], 8, 26);
        JeiUtils.addSizedInputSlot(builder, recipe.ingredients()[3], 26, 26);
        JeiUtils.addSizedInputSlot(builder, recipe.ingredients()[4], 80, 42);

        builder.addSlot(RecipeIngredientRole.OUTPUT, 80, 18)
                .addItemStack(recipe.result());
    }

    @Override
    public void draw(SolderingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 44, 20);
    }
}