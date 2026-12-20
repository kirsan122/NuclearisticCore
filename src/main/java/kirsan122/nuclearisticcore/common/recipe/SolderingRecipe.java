package kirsan122.nuclearisticcore.common.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import kirsan122.nuclearisticcore.common.init.NCItems;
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
 * Data: 04.12.2026,
 * Time: 17:45
 */
public record SolderingRecipe(ResourceLocation id, SizedIngredient[] ingredients, ItemStack result) implements Recipe<Container> {

    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        for (int i = 0; i < 5; i++) {
            SizedIngredient required = ingredients[i];
            ItemStack stackInSlot = pContainer.getItem(i);

            if (required == null || required == SizedIngredient.EMPTY || required.ingredient().isEmpty()) {
                if (!stackInSlot.isEmpty()) {
                    return false;
                }
            } else {
                if (!required.test(stackInSlot)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(Container pContainer, RegistryAccess pRegistryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (SizedIngredient sized : ingredients) {
            list.add(sized.ingredient());
        }
        return list;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NCRecipes.SOLDERING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NCRecipes.SOLDERING.get();
    }

    public static class Serializer implements RecipeSerializer<SolderingRecipe> {
        @Override
        public @NotNull SolderingRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray ingredientArray = GsonHelper.getAsJsonArray(json, "ingredients");
            SizedIngredient[] inputs = new SizedIngredient[5];
            ItemStack result = RecipeUtils.getResultType1(json);

            Arrays.fill(inputs, SizedIngredient.EMPTY);

            inputs[4] = new SizedIngredient(Ingredient.of(NCItems.TIN_NUGGET.get()), 1);

            for (int i = 0; i < Math.min(ingredientArray.size(), 5); i++) {
                JsonObject object = ingredientArray.get(i).getAsJsonObject();
                inputs[i] = SizedIngredient.fromJson(object);
            }

            return new SolderingRecipe(id, inputs, result);
        }


        @Override
        public void toNetwork(FriendlyByteBuf buffer, SolderingRecipe recipe) {
            for (int i = 0; i < recipe.ingredients.length; i++) {
                recipe.ingredients[i].toNetwork(buffer);
            }
            buffer.writeItem(recipe.result);
        }

        @Override
        public @NotNull SolderingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {

            SizedIngredient[] ingredients = new SizedIngredient[5];

            for (int i = 0; i < 5; i++) {
                ingredients[i] = SizedIngredient.fromNetwork(buffer);
            }
            ItemStack result = buffer.readItem();
            return new SolderingRecipe(id, ingredients, result);
        }
    }
}