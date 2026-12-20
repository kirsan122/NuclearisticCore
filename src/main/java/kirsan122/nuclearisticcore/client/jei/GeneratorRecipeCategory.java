package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.recipe.GeneratorFuelRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("removal")
public class GeneratorRecipeCategory implements IRecipeCategory<GeneratorFuelRecipe.FuelEntry> {
    public static final ResourceLocation UID = new ResourceLocation(NuclearisticCore.MOD_ID, "generator_fuel");
    public static final RecipeType<GeneratorFuelRecipe.FuelEntry> TYPE = new RecipeType<>(UID, GeneratorFuelRecipe.FuelEntry.class);

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated flame;
    private final IDrawable staticFlame;
    private final IDrawable slotDrawable;

    public GeneratorRecipeCategory(IGuiHelper helper, ItemStack icon) {
        ResourceLocation furnaceTexture = new ResourceLocation("minecraft", "textures/gui/container/furnace.png");

        this.background = helper.createBlankDrawable(160, 34);
        this.slotDrawable = helper.createDrawable(furnaceTexture, 55, 52, 18, 18);
        this.staticFlame = helper.createDrawable(furnaceTexture, 56, 36, 14, 14);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon);
        this.flame = helper.drawableBuilder(furnaceTexture, 176, 0, 14, 14).buildAnimated(200, IDrawableAnimated.StartDirection.BOTTOM, false);
    }

    @Override
    public RecipeType<GeneratorFuelRecipe.FuelEntry> getRecipeType() {
        return TYPE;
    }

    @Override
    public @Nullable IDrawable getBackground() {
        return background;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.nuclearisticcore.generator_fuel");
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GeneratorFuelRecipe.FuelEntry recipe, IFocusGroup focuses) {

        builder.addSlot(RecipeIngredientRole.INPUT, 1, 16)
                .addIngredients(recipe.ingredient());
    }

    @Override
    public void draw(GeneratorFuelRecipe.FuelEntry recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        slotDrawable.draw(graphics, 0, 15);
        staticFlame.draw(graphics, 2, 0);

        flame.draw(graphics, 2, 0);

        Component energyText = Component.translatable("jei.nuclearisticcore.tooltip.generator_fuel", recipe.energy());

        var font = Minecraft.getInstance().font;

        graphics.drawString(font, energyText, 24, 10, 0xFF8B8B8B, false);
    }
}
