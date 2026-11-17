package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.recipe.MechanicalSintererRecipe;
import kirsan122.nuclearisticcore.common.util.JeiUtils;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("removal")
public class MechanicalSintererRecipeCategory implements IRecipeCategory<MechanicalSintererRecipe> {
    public static final ResourceLocation UID = new ResourceLocation(NuclearisticCore.MOD_ID, "sintering");
    public static final RecipeType<MechanicalSintererRecipe> TYPE = new RecipeType<>(UID, MechanicalSintererRecipe.class);
    private static final ResourceLocation TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, "textures/gui/mechanical_sinterer_gui.png");
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated arrow;

    public MechanicalSintererRecipeCategory(IGuiHelper helper, ItemStack icon) {
        this.background = helper.createDrawable(TEXTURE, 8, 11, 161, 60);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon);

        IDrawableStatic staticArrow = helper.createDrawable(TEXTURE, 176, 0, 34, 11);
        this.arrow = helper.createAnimatedDrawable(staticArrow, 200, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public RecipeType<MechanicalSintererRecipe> getRecipeType() { return TYPE; }
    @Override
    public @Nullable IDrawable getBackground() {
        return background;
    }
    @Override
    public Component getTitle() { return Component.translatable("jei.nuclearisticcore.sintering"); }
    @Override
    public IDrawable getIcon() { return this.icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MechanicalSintererRecipe recipe, IFocusGroup focuses) {

        ItemStack[] sizedInputs1 = recipe.infusorInput().getSizedStacks();
        int count1 = recipe.infusorInput().getCount();
        var slot1 = builder.addSlot(RecipeIngredientRole.INPUT, 24, 24)
                .addItemStacks(java.util.List.of(sizedInputs1));
        JeiUtils.applyCountRendererIfNeeded(slot1, count1);
        
        ItemStack[] sizedInputs0 = recipe.baseInput().getSizedStacks();
        int count0 = recipe.baseInput().getCount();
        var slot0 = builder.addSlot(RecipeIngredientRole.INPUT, 45, 24)
                .addItemStacks(java.util.List.of(sizedInputs0));
        JeiUtils.applyCountRendererIfNeeded(slot0, count0);

        builder.addSlot(RecipeIngredientRole.OUTPUT, 105, 24)
                .addItemStack(recipe.result());
    }

    @Override
    public void draw(MechanicalSintererRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        arrow.draw(guiGraphics, 67, 26);
    }
}
