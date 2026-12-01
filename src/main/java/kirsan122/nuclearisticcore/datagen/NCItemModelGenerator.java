package kirsan122.nuclearisticcore.datagen;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.init.NCItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

/**
 * Created by kirsan122,
 * Data: 26.11.2026,
 * Time: 18:12
 */
public class NCItemModelGenerator extends ItemModelProvider {
    // I like this class
    public NCItemModelGenerator(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, NuclearisticCore.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
    //    generateNugget(NCItems.THORIUM_232_NUGGET);
        nugget(NCItems.MOLYBDENUM_NUGGET);
        ingot(NCItems.MOLYBDENUM_INGOT);

    }
    public ItemModelBuilder nugget(RegistryObject<Item> item) {
        return generate(item, "nuggets");
    }

    public ItemModelBuilder ingot(RegistryObject<Item> item) {
        return generate(item, "ingots");
    }

    public ItemModelBuilder generate(RegistryObject<Item> item, String subfolder) {
        String itemName = item.getId().getPath();
        return getBuilder(itemName)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/" + subfolder + "/" + itemName));
    }
}
