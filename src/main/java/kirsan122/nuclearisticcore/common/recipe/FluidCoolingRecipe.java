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

public record FluidCoolingRecipe(ResourceLocation id, FluidStack inputFluid, FluidStack outputFluid) implements Recipe<Container> {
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
    public RecipeSerializer<?> getSerializer() { return NCRecipes.FLUID_COOLING_SERIALIZER.get(); }
    @Override
    public RecipeType<?> getType() { return NCRecipes.FLUID_COOLING.get(); }


    public static class Serializer implements RecipeSerializer<FluidCoolingRecipe> {
        @Override
        public FluidCoolingRecipe fromJson(ResourceLocation id, JsonObject json) {

            FluidStack input = RecipeUtils.parseFluid(json, "input");

            FluidStack output = RecipeUtils.parseFluid(json, "output");
            return new FluidCoolingRecipe(id, input, output);
        }

        @Override
        public @Nullable FluidCoolingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            FluidStack input = buf.readFluidStack();
            FluidStack output = buf.readFluidStack();
            return new FluidCoolingRecipe(id, input, output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, FluidCoolingRecipe recipe) {
            buf.writeFluidStack(recipe.inputFluid);
            buf.writeFluidStack(recipe.outputFluid);
        }
    }
}