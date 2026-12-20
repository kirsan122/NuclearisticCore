package kirsan122.nuclearisticcore.client.jei;

import kirsan122.nuclearisticcore.NuclearisticCore;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Created by kirsan122,
 * Data: 24.11.2026,
 * Time: 15:53
 */
@SuppressWarnings("removal")
public abstract class UniversalRecipeCategory<R> implements IRecipeCategory<R> {
    @Nullable
    protected final IDrawable background;
    protected final IDrawable icon;
    protected final String recipeName;
    private final RecipeType<R> TYPE;
    protected final ResourceLocation TEXTURE;

    public UniversalRecipeCategory(IGuiHelper helper, ItemStack icon, Class<R> clazz, String recipeName, String texturePath, int u, int v, int w, int h) {
        this(helper, icon, clazz, recipeName, NuclearisticCore.MOD_ID, texturePath, u, v, w, h);
    }

    public UniversalRecipeCategory(IGuiHelper helper, ItemStack icon, Class<R> clazz, String recipeName, String modId, String texturePath, int u, int v, int w, int h) {
        this(helper, icon, clazz, recipeName, modId, texturePath, false, u, v, w, h);
    }

    public UniversalRecipeCategory(IGuiHelper helper, ItemStack icon, Class<R> clazz, String recipeName, String modId, String texturePath) {
        this(helper, icon, clazz, recipeName, modId, texturePath, true, 0, 0, 0, 0);
    }

    private UniversalRecipeCategory(IGuiHelper helper, ItemStack icon, Class<R> clazz, String recipeName, String modId, String texturePath, boolean isNullable, int u, int v, int w, int h) {
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon);
        this.recipeName = recipeName;
        this.TYPE = new RecipeType<>(new ResourceLocation(modId, recipeName), clazz);
        this.TEXTURE = new ResourceLocation(NuclearisticCore.MOD_ID, texturePath);
        this.background = isNullable ? null : helper.createDrawable(TEXTURE, u, v, w, h);
    }

    @Override
    public @NotNull RecipeType<R> getRecipeType() {
        return TYPE;
    }

    @Override
    public @Nullable IDrawable getBackground() {
        return background;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.nuclearisticcore." + recipeName);
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }
}
