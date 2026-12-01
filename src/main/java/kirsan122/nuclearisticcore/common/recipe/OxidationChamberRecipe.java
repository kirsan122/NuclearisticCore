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

/**
 * Created by kirsan122,
 * Data: 29.11.2026,
 * Time: 15:43
 */
public record OxidationChamberRecipe(ResourceLocation id, FluidStack inputFluid, SizedIngredient ingredient, ItemStack result) implements Recipe<Container> {
    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        return ingredient.test(pContainer.getItem(0));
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
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NCRecipes.OXIDATION_CHAMBER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NCRecipes.OXIDATION_CHAMBER_TYPE.get();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient.ingredient());
    }

    public static class Serializer implements RecipeSerializer<OxidationChamberRecipe> {
        @Override
        public @NotNull OxidationChamberRecipe fromJson(ResourceLocation id, JsonObject json) {

            SizedIngredient ingredient = RecipeUtils.getSizedIngredient(json);

            ItemStack result = RecipeUtils.getResultType1(json);

            FluidStack inputFluid = RecipeUtils.parseFluid(json, "inputFluid");

            return new OxidationChamberRecipe(id, inputFluid, ingredient, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, OxidationChamberRecipe recipe) {
            recipe.ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeFluidStack(recipe.inputFluid);
        }

        @Override
        public @NotNull OxidationChamberRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            SizedIngredient ingredient = SizedIngredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();
            FluidStack inputFluid = buffer.readFluidStack();

            return new OxidationChamberRecipe(id, inputFluid, ingredient, result);
        }
    }
}
