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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

public record ChemicalMixingRecipe(ResourceLocation id, FluidStack[] inputFluids, SizedIngredient ingredient,
                                   FluidStack outputFluid, ItemStack resultItem) implements Recipe<Container> {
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
        return resultItem.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NCRecipes.CHEMICAL_MIXING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NCRecipes.CHEMICAL_MIXING.get();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient.ingredient());
    }

    public static class Serializer implements RecipeSerializer<ChemicalMixingRecipe> {
        @Override
        public @NotNull ChemicalMixingRecipe fromJson(ResourceLocation id, JsonObject json) {
            
            SizedIngredient ingredient = RecipeUtils.getSizedIngredient(json);

            ItemStack result = RecipeUtils.getResultType2(json);

            FluidStack[] inputFluids = json.has("inputFluids")
                    ? RecipeUtils.parseFluidArray(json, 2, "inputFluids", "input_")
                    : new FluidStack[0];

            FluidStack outputFluid = json.has("outputFluid")
                    ? RecipeUtils.parseFluid(json, "outputFluid")
                    : FluidStack.EMPTY;

            return new ChemicalMixingRecipe(id, inputFluids, ingredient, outputFluid, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ChemicalMixingRecipe recipe) {
            recipe.ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.resultItem);
            RecipeUtils.writeFluidArray(buffer, recipe.inputFluids);
            buffer.writeFluidStack(recipe.outputFluid);
        }

        @Override
        public @NotNull ChemicalMixingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            SizedIngredient ingredient = SizedIngredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();
            FluidStack[] inputFluids = RecipeUtils.readFluidArray(buffer);
            FluidStack outputFluid = buffer.readFluidStack();

            return new ChemicalMixingRecipe(id, inputFluids, ingredient, outputFluid, result);
        }
    }
}
