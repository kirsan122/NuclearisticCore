package kirsan122.nuclearisticcore.common.recipe;

import com.google.gson.JsonObject;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.util.RecipeUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record CrushingRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, ItemStack resultSecond, float secondChance) implements Recipe<Container> {
    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        if (ingredient.isEmpty()) {
            return true;
        }
        return ingredient.test(pContainer.getItem(0));
    }
    @Override
    public ItemStack assemble(Container pContainer, RegistryAccess pRegistryAccess) { return result.copy(); }
    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) { return true; }
    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) { return result; }
    @Override
    public ResourceLocation getId() { return id; }
    @Override
    public RecipeSerializer<?> getSerializer() { return NCRecipes.CRUSHING_SERIALIZER.get(); }
    @Override
    public RecipeType<?> getType() { return NCRecipes.CRUSHING.get(); }
    @Override
    public net.minecraft.core.NonNullList<Ingredient> getIngredients() {
        net.minecraft.core.NonNullList<Ingredient> list = net.minecraft.core.NonNullList.create();
        list.add(this.ingredient);
        return list;
    }

    public static class Serializer implements RecipeSerializer<CrushingRecipe> {
        @Override
        public CrushingRecipe fromJson(ResourceLocation pRecipeId, JsonObject json) {
            Ingredient ingredient = RecipeUtils.getIngredient(json);

            ItemStack result = RecipeUtils.getResultType1(json);

            ItemStack resultSecond = ItemStack.EMPTY;
            float chance = 0.0f;
            if (json.has("resultSecond")) {
                JsonObject secondObj = GsonHelper.getAsJsonObject(json, "resultSecond");
                resultSecond = ShapedRecipe.itemStackFromJson(secondObj);
                chance = GsonHelper.getAsFloat(secondObj, "chance", 1.0f);
            }
            return new CrushingRecipe(pRecipeId, ingredient, result, resultSecond, chance);
        }

        @Override
        public @Nullable CrushingRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient ingredient = Ingredient.fromNetwork(pBuffer);
            ItemStack result = pBuffer.readItem();
            ItemStack resultSecond = pBuffer.readItem();
            float chance = pBuffer.readFloat();
            return new CrushingRecipe(pRecipeId, ingredient, result, resultSecond, chance);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, CrushingRecipe pRecipe) {
            pRecipe.ingredient.toNetwork(pBuffer);
            pBuffer.writeItem(pRecipe.result);
            pBuffer.writeItem(pRecipe.resultSecond);
            pBuffer.writeFloat(pRecipe.secondChance);
        }
    }
}
