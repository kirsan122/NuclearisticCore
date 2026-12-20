package kirsan122.nuclearisticcore.common.recipe;

import com.google.gson.JsonObject;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.inventory.SizedIngredient;
import kirsan122.nuclearisticcore.common.util.RecipeUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record SinteringRecipe(ResourceLocation id, SizedIngredient baseInput, SizedIngredient infusorInput, ItemStack result) implements Recipe<Container> {
    @Override
    public boolean matches(Container container, Level level) {
        if (level.isClientSide()) return false;

        return baseInput.test(container.getItem(0)) && infusorInput.test(container.getItem(1));
    }
    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return result.copy();
    }
    @Override
    public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) { return result; }
    @Override
    public ResourceLocation getId() { return id; }
    @Override
    public RecipeSerializer<?> getSerializer() { return NCRecipes.SINTERING_SERIALIZER.get(); }
    @Override
    public RecipeType<?> getType() { return NCRecipes.SINTERING.get(); }
    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> vanillaList = NonNullList.create();

        vanillaList.add(baseInput.ingredient());
        vanillaList.add(infusorInput.ingredient());
        return vanillaList;
    }

    public static class Serializer implements RecipeSerializer<SinteringRecipe> {
        @Override
        public SinteringRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            SizedIngredient baseInput = RecipeUtils.getSizedIngredient(json, "base");
            SizedIngredient infusorInput = RecipeUtils.getSizedIngredient(json, "infusor");
            ItemStack output = RecipeUtils.getResultType1(json);

            return new SinteringRecipe(recipeId, baseInput, infusorInput, output);
        }

        @Override
        public @Nullable SinteringRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            SizedIngredient baseInput = SizedIngredient.fromNetwork(buffer);
            SizedIngredient infusorInput = SizedIngredient.fromNetwork(buffer);
            ItemStack output = buffer.readItem();

            return new SinteringRecipe(recipeId, baseInput, infusorInput, output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SinteringRecipe recipe) {
            recipe.baseInput.toNetwork(buffer);
            recipe.infusorInput.toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }
}
