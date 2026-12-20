package kirsan122.nuclearisticcore.common.recipe;

import com.google.gson.JsonObject;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.util.RecipeUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public record DistillationRecipe(ResourceLocation id, FluidStack inputFluid, FluidStack[] outputs) implements Recipe<Container> {
    @Override
    public boolean matches(Container pContainer, Level pLevel) { return false; }
    @Override
    public ItemStack assemble(Container pContainer, RegistryAccess pRegistryAccess) { return ItemStack.EMPTY; }
    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) { return true; }
    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) { return ItemStack.EMPTY; }
    @Override
    public ResourceLocation getId() { return id; }
    @Override
    public RecipeSerializer<?> getSerializer() { return NCRecipes.DISTILLATION_SERIALIZER.get(); }
    @Override
    public RecipeType<?> getType() {
        return NCRecipes.DISTILLATION.get();
    }

    public static class Serializer implements RecipeSerializer<DistillationRecipe> {
        @Override
        public DistillationRecipe fromJson(ResourceLocation id, JsonObject json) {

            FluidStack input = RecipeUtils.parseFluid(json, "input");

            FluidStack[] outputs = RecipeUtils.parseFluidArray(json, 4, "outputs", "output_");

            return new DistillationRecipe(id, input, outputs);
        }

        @Override
        public @Nullable DistillationRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            FluidStack input = buffer.readFluidStack();
            FluidStack[] outputs = RecipeUtils.readFluidArray(buffer);
            return new DistillationRecipe(id, input, outputs);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, DistillationRecipe recipe) {
            buffer.writeFluidStack(recipe.inputFluid);
            RecipeUtils.writeFluidArray(buffer, recipe.outputs);
        }
    }
}
