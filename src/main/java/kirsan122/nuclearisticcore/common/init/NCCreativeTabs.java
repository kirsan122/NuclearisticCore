package kirsan122.nuclearisticcore.common.init;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.api.liquid.FluidObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class NCCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NuclearisticCore.MOD_ID);

    public static final RegistryObject<CreativeModeTab> TAB_BLOCKS = CREATIVE_MODE_TABS.register("tab_blocks",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(NCMachineBlocks.CRUSHER.get()))
                    .title(Component.translatable("creative_tab.nuclearisticcore.blocks"))
                    .displayItems((p, output) -> {
                        output.accept(NCBlockItems.GENERATOR_ITEM.get());
                        output.accept(NCBlockItems.CRUSHER_ITEM.get());
                        output.accept(NCBlockItems.ELECTRIC_FURNACE_ITEM.get());
                        output.accept(NCBlockItems.MECHANICAL_SINTERER_ITEM.get());
                        output.accept(NCBlockItems.ENERGY_STORAGE_ITEM.get());
                        output.accept(NCBlockItems.SOLDERING_BENCH_ITEM.get());
                        output.accept(NCBlockItems.CHEMICAL_MIXER_ITEM.get());
                        output.accept(NCBlockItems.CENTRIFUGE_ITEM.get());
                        output.accept(NCBlockItems.DISTILLATION_COLUMN_BASE_ITEM.get());
                        output.accept(NCBlockItems.DISTILLATION_COLUMN_SECTION_ITEM.get());
                        output.accept(NCBlockItems.DISTILLATION_COLUMN_TOP_ITEM.get());
                        output.accept(NCBlockItems.ELECTROLYZER_ITEM.get());
                        output.accept(NCBlockItems.AIR_COLLECTOR_ITEM.get());
                        output.accept(NCBlockItems.FLUID_COOLER_ITEM.get());
                        output.accept(NCBlockItems.CATALYTIC_REFORMER_ITEM.get());
                        output.accept(NCBlockItems.OXIDATION_CHAMBER_ITEM.get());
                        output.accept(NCBlockItems.PYROLYSIS_OVEN_ITEM.get());
                        output.accept(NCBlockItems.FLUID_TANK_ITEM.get());
                        output.accept(NCBlockItems.STEAM_TURBINE_CASING_ITEM.get());
                        output.accept(NCBlockItems.STEAM_VALVE_ITEM.get());
                        output.accept(NCBlockItems.STEAM_TURBOGENERATOR_ITEM.get());
                        output.accept(NCBlockItems.STEAM_TURBINE_ROTOR_ITEM.get());
                        output.accept(NCItems.STEAM_TURBINE_BLADE.get());
                        output.accept(NCBlockItems.MACHINE_FRAME_ITEM.get());
                        output.accept(NCBlockItems.ADVANCED_MACHINE_FRAME_ITEM.get());
                        output.accept(NCBlockItems.COPPER_CABLE_ITEM.get());
                        output.accept(NCBlockItems.INSULATED_COPPER_CABLE.get());
                        output.accept(NCBlockItems.ASHEN_CLOVER_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_LOG_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_WOOD_ITEM.get());
                        output.accept(NCBlockItems.STRIPPED_HEVEA_LOG_ITEM.get());
                        output.accept(NCBlockItems.STRIPPED_HEVEA_WOOD_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_PLANKS_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_STAIRS_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_SLAB_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_FENCE_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_FENCE_GATE_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_DOOR_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_TRAPDOOR_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_PRESSURE_PLATE_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_BUTTON_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_SIGN_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_HANGING_SIGN_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_LEAVES_ITEM.get());
                        output.accept(NCBlockItems.HEVEA_SAPLING_ITEM.get());
                        output.accept(NCBlockItems.TIN_ORE_ITEM.get());
                        output.accept(NCBlockItems.LEAD_ORE_ITEM.get());
                        output.accept(NCBlockItems.SILVER_ORE_ITEM.get());
                        output.accept(NCBlockItems.DEEPSLATE_TIN_ORE_ITEM.get());
                        output.accept(NCBlockItems.DEEPSLATE_LEAD_ORE_ITEM.get());
                        output.accept(NCBlockItems.DEEPSLATE_SILVER_ORE_ITEM.get());
                        output.accept(NCBlockItems.DEEPSLATE_URANIUM_ORE_ITEM.get());
                        output.accept(NCBlockItems.DEEPSLATE_THORIUM_ORE_ITEM.get());
                        output.accept(NCBlockItems.RAW_TIN_BLOCK_ITEM.get());
                        output.accept(NCBlockItems.RAW_LEAD_BLOCK_ITEM.get());
                        output.accept(NCBlockItems.TIN_BLOCK_ITEM.get());
                        output.accept(NCBlockItems.LEAD_BLOCK_ITEM.get());

                    }).build());

    public static final RegistryObject<CreativeModeTab> TAB_ITEMS = CREATIVE_MODE_TABS.register("tab_items",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(NCItems.TIN_INGOT.get()))
                    .title(Component.translatable("creative_tab.nuclearisticcore.items"))
                    .displayItems((p, output) -> {
                        output.accept(NCItems.RAW_TIN.get());
                        output.accept(NCItems.RAW_LEAD.get());
                        output.accept(NCItems.RAW_SILVER.get());
                        output.accept(NCItems.RAW_URANIUM.get());
                        output.accept(NCItems.RAW_THORIUM.get());
                        output.accept(NCItems.TIN_INGOT.get());
                        output.accept(NCItems.LEAD_INGOT.get());
                        output.accept(NCItems.SILVER_INGOT.get());
                        output.accept(NCItems.SILICON.get());
                        output.accept(NCItems.MOLYBDENUM_INGOT.get());
                        output.accept(NCItems.URANIUM_INGOT.get());
                        output.accept(NCItems.THORIUM_232_INGOT.get());

                        output.accept(NCItems.BRONZE_INGOT.get());
                        output.accept(NCItems.STEEL_INGOT.get());
                        output.accept(NCItems.COAL_DUST.get());
                        output.accept(NCItems.TIN_DUST.get());
                        output.accept(NCItems.COPPER_DUST.get());
                        output.accept(NCItems.IRON_DUST.get());
                        output.accept(NCItems.GOLD_DUST.get());
                        output.accept(NCItems.LEAD_DUST.get());
                        output.accept(NCItems.URANIUM_DUST.get());

                        output.accept(NCItems.TIN_NUGGET.get());
                        output.accept(NCItems.SILVER_NUGGET.get());
                        output.accept(NCItems.MOLYBDENUM_NUGGET.get());
                        output.accept(NCItems.RHODIUM_NUGGET.get());

                        output.accept(NCItems.BRONZE_DUST.get());
                        output.accept(NCItems.STEEL_DUST.get());
                        output.accept(NCItems.TIN_PLATE.get());
                        output.accept(NCItems.COPPER_PLATE.get());
                        output.accept(NCItems.IRON_PLATE.get());
                        output.accept(NCItems.LEAD_PLATE.get());
                        output.accept(NCItems.GOLD_PLATE.get());
                        output.accept(NCItems.BRONZE_PLATE.get());
                        output.accept(NCItems.STEEL_PLATE.get());
                        output.accept(NCItems.TIN_SHELL.get());

                        output.accept(NCItems.IRON_SHELL.get());
                        output.accept(NCItems.STEEL_SHELL.get());
                        output.accept(NCItems.COPPER_WIRE.get());
                        output.accept(NCItems.GOLD_WIRE.get());
                        output.accept(NCItems.COPPER_COIL.get());
                        output.accept(NCItems.CAPACITOR.get());
                        output.accept(NCItems.HIGH_VOLTAGE_CAPACITOR.get());
                        output.accept(NCItems.SILICON_CHIP.get());
                        output.accept(NCItems.MICROPROCESSOR.get());
                        output.accept(NCItems.PRINTED_CIRCUIT_BOARD.get());
                        output.accept(NCItems.CIRCUIT.get());
                        output.accept(NCItems.ADVANCED_CIRCUIT.get());
                        output.accept(NCItems.TIN_CATALYST.get());
                        output.accept(NCItems.FAN.get());
                        output.accept(NCItems.HEAT_EXCHANGER.get());

                        output.accept(NCItems.LATEX_DISC.get());
                        output.accept(NCItems.RAW_RUBBER.get());
                        output.accept(NCItems.PURIFIED_RUBBER.get());
                        output.accept(NCItems.RUBBER.get());
                        output.accept(NCItems.BAKELITE.get());
                        output.accept(NCItems.PLASTIC_SHEET.get());
                        output.accept(NCItems.STEAM_TURBINE_BLADE.get());
                        output.accept(NCItems.COAL_COKE.get());
                        output.accept(NCItems.PETROLEUM_COKE.get());
                        output.accept(NCItems.METALLIC_ASH.get());
                        output.accept(NCItems.URANIUM_OXIDE.get());
                        output.accept(NCItems.DEPLETED_URANYL_NITRATE.get());
                        output.accept(NCItems.URANYL_NITRATE.get());
                        output.accept(NCItems.ENRICHED_URANYL_NITRATE.get());

                        output.accept(NCItems.URANIUM_238_INGOT.get());
                        output.accept(NCItems.URANIUM_235_INGOT.get());
                        output.accept(NCItems.URANIUM_233_INGOT.get());
                        output.accept(NCItems.PLUTONIUM_239_INGOT.get());
                        output.accept(NCItems.PLUTONIUM_240_INGOT.get());
                        output.accept(NCItems.THORIUM_232_NUGGET.get());
                        output.accept(NCItems.TECHNETIUM_99_NUGGET.get());

                        output.accept(NCItems.URANIUM_238_NUGGET.get());
                        output.accept(NCItems.URANIUM_235_NUGGET.get());
                        output.accept(NCItems.URANIUM_233_NUGGET.get());
                        output.accept(NCItems.PLUTONIUM_239_NUGGET.get());
                        output.accept(NCItems.PLUTONIUM_240_NUGGET.get());

                    }).build());
    public static final RegistryObject<CreativeModeTab> TAB_TOOLS = CREATIVE_MODE_TABS.register("tab_tools",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(NCItems.ENGINEERING_HAMMER.get()))
                    .title(Component.translatable("creative_tab.nuclearisticcore.tools"))
                    .displayItems((p, output) -> {
                        output.accept(NCItems.ENGINEERING_HAMMER.get());
                        output.accept(NCItems.WIRE_CUTTERS.get());
                        output.accept(NCItems.IRON_KNIFE.get());
                        output.accept(NCItems.DIAMOND_KNIFE.get());
                        output.accept(NCItems.NETHERITE_KNIFE.get());
                        output.accept(NCItems.BATTERY.get());
                        ItemStack chargedBattery = new ItemStack(NCItems.BATTERY.get());
                        chargedBattery.getOrCreateTag().putInt("energy", 10000);
                        output.accept(chargedBattery);
                        output.accept(NCItems.STEAM_TURBINE_BLADE.get());
                        output.accept(NCItems.ANTI_RADIATION_HELMET.get());
                        output.accept(NCItems.ANTI_RADIATION_CHESTPLATE.get());
                        output.accept(NCItems.ANTI_RADIATION_LEGGINGS.get());
                        output.accept(NCItems.ANTI_RADIATION_BOOTS.get());
                        output.accept(NCBlockItems.CLAY_BOWL_ITEM.get());
                        output.accept(NCItems.HEVEA_BOAT.get());
                        output.accept(NCItems.HEVEA_CHEST_BOAT.get());
                        output.accept(NCItems.UPGRADE_SPEED.get());
                        output.accept(NCItems.UPGRADE_ENERGY.get());
                        for (FluidObject fluidObject : NCFluids.ALL_NC_FLUIDS) {
                            if (fluidObject.getBucket() != null) {
                                output.accept(fluidObject.getBucket());
                            }
                        }
                    }).build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
