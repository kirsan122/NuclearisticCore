package kirsan122.nuclearisticcore.common.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.Arrays;
import java.util.function.Predicate;

public record SizedIngredient(Ingredient ingredient, int count) implements Predicate<ItemStack> {
    public static final SizedIngredient EMPTY = new SizedIngredient(Ingredient.EMPTY, 0);

    @Override
    public boolean test(ItemStack stack) {
        return this.ingredient.test(stack) && stack.getCount() >= this.count;
    }

    public boolean isEmpty() { return this.count <= 0 || this.ingredient.isEmpty(); }

    public ItemStack[] getSizedStacks() {
        return Arrays.stream(this.ingredient.getItems())
                .map(stack -> {
                    ItemStack copy = stack.copy();
                    copy.setCount(this.count);
                    return copy;
                })
                .toArray(ItemStack[]::new);
    }

    public static SizedIngredient fromJson(JsonObject json) {

        Ingredient ingredient = Ingredient.fromJson(json);

        int count = GsonHelper.getAsInt(json, "count", 1);
        return new SizedIngredient(ingredient, count);
    }

    public JsonElement toJson() {
        JsonElement element = this.ingredient.toJson();
        if (this.count > 1) {
            if (element.isJsonObject()) {
                element.getAsJsonObject().addProperty("count", this.count);
            } else {
                JsonObject wrapper = new JsonObject();
                wrapper.add("ingredient", element);
                wrapper.addProperty("count", this.count);
                return wrapper;
            }
        }
        return element;
    }


    public void toNetwork(FriendlyByteBuf buffer) {
        this.ingredient.toNetwork(buffer);
        buffer.writeVarInt(this.count);
    }

    public static SizedIngredient fromNetwork(FriendlyByteBuf buffer) {
        Ingredient ingredient = Ingredient.fromNetwork(buffer);
        int count = buffer.readVarInt();
        return new SizedIngredient(ingredient, count);
    }
}