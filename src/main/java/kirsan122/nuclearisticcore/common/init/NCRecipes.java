package kirsan122.nuclearisticcore.common.init;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.recipe.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class NCRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, NuclearisticCore.MOD_ID);

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, NuclearisticCore.MOD_ID);

    public static final RegistryObject<RecipeType<CrusherRecipe>> CRUSHER_RECIPE_TYPE = RECIPE_TYPES.register(
            "crushing", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<CrusherRecipe>> CRUSHER_SERIALIZER =
            SERIALIZERS.register("crushing", CrusherRecipe.Serializer::new);

    public static final RegistryObject<RecipeSerializer<GeneratorRecipe>> GENERATOR_FUEL_SERIALIZER =
            SERIALIZERS.register("generator_fuel", GeneratorRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<GeneratorRecipe>> GENERATOR_FUEL_TYPE =
            RECIPE_TYPES.register("generator_fuel", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeType<MechanicalSintererRecipe>> MECHANICAL_SINTERER_TYPE =
            RECIPE_TYPES.register("sintering", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<MechanicalSintererRecipe>> MECHANICAL_SINTERER_SERIALIZER =
            SERIALIZERS.register("sintering", MechanicalSintererRecipe.Serializer::new);


    public static final RegistryObject<RecipeType<DistillationColumnRecipe>> DISTILLATION_COLUMN_TYPE =
            RECIPE_TYPES.register("distillation", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<DistillationColumnRecipe>> DISTILLATION_COLUMN_SERIALIZER =
            SERIALIZERS.register("distillation", DistillationColumnRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<ElectrolyzerRecipe>> ELECTROLYZER_TYPE =
            RECIPE_TYPES.register("electrolysis", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<ElectrolyzerRecipe>> ELECTROLYZER_SERIALIZER =
            SERIALIZERS.register("electrolysis", ElectrolyzerRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<FluidCoolerRecipe>> FLUID_COOLER_TYPE =
            RECIPE_TYPES.register("fluid_cooling", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "fluid_cooling";
                }
            });
    public static final RegistryObject<RecipeSerializer<FluidCoolerRecipe>> FLUID_COOLER_SERIALIZER =
            SERIALIZERS.register("fluid_cooling", FluidCoolerRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CatalyticReformerRecipe>> CATALYTIC_REFORMER_TYPE =
            RECIPE_TYPES.register("catalytic_reforming", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "catalytic_reforming";}
            });
    public static final RegistryObject<RecipeSerializer<CatalyticReformerRecipe>> CATALYTIC_REFORMER_SERIALIZER =
            SERIALIZERS.register("catalytic_reforming", CatalyticReformerRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<ChemicalMixerRecipe>> CHEMICAL_MIXER_TYPE =
            RECIPE_TYPES.register("chemical_mixing", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "chemical_mixing";}
            });
    public static final RegistryObject<RecipeSerializer<ChemicalMixerRecipe>> CHEMICAL_MIXER_SERIALIZER =
            SERIALIZERS.register("chemical_mixing", ChemicalMixerRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<FluidPyrolysisOvenRecipe>> FLUID_PYROLYSIS_OVEN_TYPE =
            RECIPE_TYPES.register("fluid_pyrolysis", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "fluid_pyrolysis";}
            });
    public static final RegistryObject<RecipeSerializer<FluidPyrolysisOvenRecipe>> FLUID_PYROLYSIS_OVEN_SERIALIZER =
            SERIALIZERS.register("fluid_pyrolysis", FluidPyrolysisOvenRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<SolidPyrolysisOvenRecipe>> SOLID_PYROLYSIS_OVEN_TYPE =
            RECIPE_TYPES.register("solid_pyrolysis", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "solid_pyrolysis";}
            });
    public static final RegistryObject<RecipeSerializer<SolidPyrolysisOvenRecipe>> SOLID_PYROLYSIS_OVEN_SERIALIZER =
            SERIALIZERS.register("solid_pyrolysis", SolidPyrolysisOvenRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CentrifugeRecipe>> CENTRIFUGE_TYPE =
            RECIPE_TYPES.register("centrifugation", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "centrifugation";}
            });
    public static final RegistryObject<RecipeSerializer<CentrifugeRecipe>> CENTRIFUGE_SERIALIZER =
            SERIALIZERS.register("centrifugation", CentrifugeRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<OxidationChamberRecipe>> OXIDATION_CHAMBER_TYPE =
            RECIPE_TYPES.register("oxidation", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "oxidation";}
            });
    public static final RegistryObject<RecipeSerializer<OxidationChamberRecipe>> OXIDATION_CHAMBER_SERIALIZER =
            SERIALIZERS.register("oxidation", OxidationChamberRecipe.Serializer::new);

}
