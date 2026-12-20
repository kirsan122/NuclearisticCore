package kirsan122.nuclearisticcore.common.util;

import kirsan122.nuclearisticcore.NuclearisticCore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class NCTags {
    public static class Items {
        public static final TagKey<Item> ALL_UPGRADES = ItemTags.create(new ResourceLocation(NuclearisticCore.MOD_ID, "all_upgrades"));
        public static final TagKey<Item> CATALYTIC_REFORMER_CATALYSTS = ItemTags.create(new ResourceLocation(NuclearisticCore.MOD_ID, "catalytic_reformer_catalysts"));
    }

    public static class Blocks {
        // casing and valve
        public static final TagKey<Block> STEAM_TURBINE_CASING = BlockTags.create(new ResourceLocation(NuclearisticCore.MOD_ID, "steam_turbine_casing"));

    }
}
