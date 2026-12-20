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

    public static final RegistryObject<RecipeType<CrushingRecipe>> CRUSHING = RECIPE_TYPES.register(
            "crushing", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<CrushingRecipe>> CRUSHING_SERIALIZER =
            SERIALIZERS.register("crushing", CrushingRecipe.Serializer::new);

    public static final RegistryObject<RecipeSerializer<GeneratorFuelRecipe>> GENERATOR_FUEL_SERIALIZER =
            SERIALIZERS.register("generator_fuel", GeneratorFuelRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<GeneratorFuelRecipe>> GENERATOR_FUEL_TYPE =
            RECIPE_TYPES.register("generator_fuel", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeType<SinteringRecipe>> SINTERING =
            RECIPE_TYPES.register("sintering", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<SinteringRecipe>> SINTERING_SERIALIZER =
            SERIALIZERS.register("sintering", SinteringRecipe.Serializer::new);


    public static final RegistryObject<RecipeType<DistillationRecipe>> DISTILLATION =
            RECIPE_TYPES.register("distillation", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<DistillationRecipe>> DISTILLATION_SERIALIZER =
            SERIALIZERS.register("distillation", DistillationRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<ElectrolysisRecipe>> ELECTROLYSIS =
            RECIPE_TYPES.register("electrolysis", () -> new RecipeType<>() {});
    public static final RegistryObject<RecipeSerializer<ElectrolysisRecipe>> ELECTROLYSIS_SERIALIZER =
            SERIALIZERS.register("electrolysis", ElectrolysisRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<FluidCoolingRecipe>> FLUID_COOLING =
            RECIPE_TYPES.register("fluid_cooling", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "fluid_cooling";
                }
            });
    public static final RegistryObject<RecipeSerializer<FluidCoolingRecipe>> FLUID_COOLING_SERIALIZER =
            SERIALIZERS.register("fluid_cooling", FluidCoolingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CatalyticReformingRecipe>> CATALYTIC_REFORMING =
            RECIPE_TYPES.register("catalytic_reforming", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "catalytic_reforming";}
            });
    public static final RegistryObject<RecipeSerializer<CatalyticReformingRecipe>> CATALYTIC_REFORMING_SERIALIZER =
            SERIALIZERS.register("catalytic_reforming", CatalyticReformingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<ChemicalMixingRecipe>> CHEMICAL_MIXING =
            RECIPE_TYPES.register("chemical_mixing", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "chemical_mixing";}
            });
    public static final RegistryObject<RecipeSerializer<ChemicalMixingRecipe>> CHEMICAL_MIXING_SERIALIZER =
            SERIALIZERS.register("chemical_mixing", ChemicalMixingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<FluidPyrolysisRecipe>> FLUID_PYROLYSIS =
            RECIPE_TYPES.register("fluid_pyrolysis", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "fluid_pyrolysis";}
            });
    public static final RegistryObject<RecipeSerializer<FluidPyrolysisRecipe>> FLUID_PYROLYSIS_SERIALIZER =
            SERIALIZERS.register("fluid_pyrolysis", FluidPyrolysisRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<SolidPyrolysisRecipe>> SOLID_PYROLYSIS =
            RECIPE_TYPES.register("solid_pyrolysis", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "solid_pyrolysis";}
            });
    public static final RegistryObject<RecipeSerializer<SolidPyrolysisRecipe>> SOLID_PYROLYSIS_SERIALIZER =
            SERIALIZERS.register("solid_pyrolysis", SolidPyrolysisRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CentrifugationRecipe>> CENTRIFUGATION =
            RECIPE_TYPES.register("centrifugation", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "centrifugation";}
            });
    public static final RegistryObject<RecipeSerializer<CentrifugationRecipe>> CENTRIFUGATION_SERIALIZER =
            SERIALIZERS.register("centrifugation", CentrifugationRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<OxidationRecipe>> OXIDATION =
            RECIPE_TYPES.register("oxidation", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "oxidation";}
            });
    public static final RegistryObject<RecipeSerializer<OxidationRecipe>> OXIDATION_SERIALIZER =
            SERIALIZERS.register("oxidation", OxidationRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<SolderingRecipe>> SOLDERING =
            RECIPE_TYPES.register("soldering", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "soldering";}
            });
    public static final RegistryObject<RecipeSerializer<SolderingRecipe>> SOLDERING_SERIALIZER =
            SERIALIZERS.register("soldering", SolderingRecipe.Serializer::new);


}