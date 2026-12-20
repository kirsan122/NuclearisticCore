package kirsan122.nuclearisticcore.common.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.SizedIngredient;
import kirsan122.nuclearisticcore.common.util.RecipeUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

/**
 * Created by kirsan122,
 * Data: 17.11.2026,
 * Time: 14:48
 */
public record CentrifugationRecipe(ResourceLocation id, SizedIngredient ingredient, ItemStack[] results) implements Recipe<Container> {

    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        return ingredient.test(pContainer.getItem(0));
    }

    @Override
    public ItemStack assemble(Container pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient.ingredient());
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NCRecipes.CENTRIFUGATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NCRecipes.CENTRIFUGATION.get();
    }

    @Override
    public ItemStack[] results() {
        ItemStack[] copies = new ItemStack[results.length];
        for (int i = 0; i < results.length; i++) {
            copies[i] = results[i].copy();
        }
        return copies;
    }

    public static class Serializer implements RecipeSerializer<CentrifugationRecipe> {
        @Override
        public @NotNull CentrifugationRecipe fromJson(ResourceLocation id, JsonObject json) {

            SizedIngredient ingredient = RecipeUtils.getSizedIngredient(json);

            JsonArray resultsArray = GsonHelper.getAsJsonArray(json, "result");

            ItemStack[] outputs = new ItemStack[4];

            Arrays.fill(outputs, ItemStack.EMPTY);

            for (int i = 0; i < Math.min(resultsArray.size(), 4); i++) {
                JsonObject object = resultsArray.get(i).getAsJsonObject();
                ItemStack stack = ShapedRecipe.itemStackFromJson(object);
                outputs[i] = stack;
            }

            return new CentrifugationRecipe(id, ingredient, outputs);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CentrifugationRecipe recipe) {
            recipe.ingredient.toNetwork(buffer);
            for (int i = 0; i < 4; i++) {
                buffer.writeItem(recipe.results[i]);
            }
        }

        @Override
        public @NotNull CentrifugationRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            SizedIngredient ingredient = SizedIngredient.fromNetwork(buffer);
            ItemStack[] outputs = new ItemStack[4];

            for (int i = 0; i < 4; i++) {
                outputs[i] = buffer.readItem();
            }

            return new CentrifugationRecipe(id, ingredient, outputs);
        }
    }
}
