package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.client.gui.screens.OxidationChamberScreen;
import kirsan122.nuclearisticcore.common.blockEntity.machines.OxidationChamberBlockEntity;
import kirsan122.nuclearisticcore.common.recipe.OxidationChamberRecipe;
import kirsan122.nuclearisticcore.common.util.JeiUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IClickableIngredient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Created by kirsan122,
 * Data: 01.12.2026,
 * Time: 15:18
 */
public class OxidationChamberRecipeCategory extends UniversalRecipeCategory<OxidationChamberRecipe> {
    private final IDrawableAnimated arrow;

    public OxidationChamberRecipeCategory(IGuiHelper helper, ItemStack icon) {
        super(helper, icon, OxidationChamberRecipe.class, "oxidation", "textures/gui/jei/oxidtion_chamber.png", 0, 0, 85, 56);
        IDrawableStatic staticArrow = helper.createDrawable(TEXTURE, 90, 0, 22, 8);
        this.arrow = helper.createAnimatedDrawable(staticArrow, 200, IDrawableAnimated.StartDirection.BOTTOM, false);
    }

    @Override
    public void draw(@NotNull OxidationChamberRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 42, 24);
        graphics.blit(TEXTURE, 3, 8, 90, 0, 22, 8);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, OxidationChamberRecipe recipe, @NotNull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 3, 2)
                .addFluidStack(recipe.inputFluid().getFluid(), recipe.inputFluid().getAmount())
                .setFluidRenderer(recipe.inputFluid().getAmount(), false, 16, 52);

        builder.addSlot(RecipeIngredientRole.INPUT, 24, 21)
                .addIngredients(recipe.getIngredients().get(0));

        builder.addSlot(RecipeIngredientRole.OUTPUT, 67, 20)
                .addItemStack(recipe.result());
    }

    public static class GuiHandler implements IGuiContainerHandler<OxidationChamberScreen> {

        @Override
        public @NotNull Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(OxidationChamberScreen screen, double mouseX, double mouseY) {
            var blockEntity = screen.getMenu().getBlockEntity();

            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();

            if (JeiUtils.isMouseOver(mouseX, mouseY, 41, 11, 56, 62)) {
                return JeiUtils.func_111(blockEntity, OxidationChamberBlockEntity::getTankCapability, 0, guiLeft, guiTop, 41, 11, 50);
            }

            return Optional.empty();
        }
    }
}
