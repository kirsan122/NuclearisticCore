package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.common.recipe.CrushingRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class CrusherRecipeCategory extends UniversalRecipeCategory<CrushingRecipe> {
    private final IDrawableAnimated arrow;

    public CrusherRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, CrushingRecipe.class, "crushing", "textures/gui/crusher_gui.png", 7, 13, 162, 65);

        IDrawableStatic staticArrow = helper.createDrawable(TEXTURE, 176, 14, 24, 17);
        this.arrow = helper.createAnimatedDrawable(staticArrow, 180, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CrushingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 49, 4)
                .addIngredients(recipe.getIngredients().get(0));

        builder.addSlot(RecipeIngredientRole.OUTPUT, 109, 22)
                .addItemStack(recipe.result());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 109, 46)
                .addItemStack(recipe.resultSecond())
                .addRichTooltipCallback((recipeSlotView, tooltip) -> {
                    if (!recipe.resultSecond().isEmpty()) {
                        int percentChance = (int) (recipe.secondChance() * 100);

                        tooltip.add(Component.translatable("jei.nuclearisticcore.chance", percentChance));
                    }
                });
    }

    @Override
    public void draw(CrushingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 72, 22);
    }
}
