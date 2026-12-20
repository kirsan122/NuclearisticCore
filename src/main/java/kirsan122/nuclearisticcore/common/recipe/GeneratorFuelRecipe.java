package kirsan122.nuclearisticcore.common.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record GeneratorFuelRecipe(ResourceLocation id, List<FuelEntry> fuelEntries) implements Recipe<Container> {
    public int getBurnTime(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        for (FuelEntry entry : this.fuelEntries) {
            if (entry.isItemValid(stack)) {
                return entry.energy() / 20;
            }
        }
        return 0;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return true;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NCRecipes.GENERATOR_FUEL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NCRecipes.GENERATOR_FUEL_TYPE.get();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (FuelEntry entry : this.fuelEntries) {
            if (entry.ingredient() != null) {
                list.add(entry.ingredient());
            }
        }
        return list;
    }

    public static class Serializer implements RecipeSerializer<GeneratorFuelRecipe> {

        @Override
        public GeneratorFuelRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            List<FuelEntry> entries = new ArrayList<>();

            if (json.has("fuels") && json.get("fuels").isJsonArray()) {
                JsonArray jsonArray = json.getAsJsonArray("fuels");

                for (JsonElement element : jsonArray) {
                    if (!element.isJsonObject()) {
                        throw new JsonSyntaxException("Each element in the 'fuels' array must be a JSON object");
                    }
                    entries.add(FuelEntry.fromJson(element.getAsJsonObject()));
                }

            } else {
                throw new JsonSyntaxException("The 'fuels' array is missing from the fuel generator recipe");
            }

            return new GeneratorFuelRecipe(recipeId, entries);
        }

        @Override
        public @Nullable GeneratorFuelRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            int size = buffer.readInt();
            List<FuelEntry> entries = new ArrayList<>(size);

            for (int i = 0; i < size; i++) {
                entries.add(FuelEntry.fromNetwork(buffer));
            }

            return new GeneratorFuelRecipe(recipeId, entries);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, GeneratorFuelRecipe recipe) {
            buffer.writeInt(recipe.fuelEntries.size());
            for (FuelEntry entry : recipe.fuelEntries) {
                entry.toNetwork(buffer);
            }
        }
    }

    public record FuelEntry(Ingredient ingredient, int energy) {

        public boolean isItemValid(ItemStack stack) {
            return this.ingredient != null && this.ingredient.test(stack);
        }

        public static FuelEntry fromJson(JsonObject json) {
            Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"));
            int energy = GsonHelper.getAsInt(json, "energy");
            return new FuelEntry(ingredient, energy);
        }

        public void toNetwork(FriendlyByteBuf buffer) {
            this.ingredient.toNetwork(buffer);
            buffer.writeInt(this.energy);
        }

        public static FuelEntry fromNetwork(FriendlyByteBuf buffer) {
            Ingredient ingredient = Ingredient.fromNetwork(buffer);
            int energy = buffer.readInt();
            return new FuelEntry(ingredient, energy);
        }
    }
}
