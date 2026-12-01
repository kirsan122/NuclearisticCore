package kirsan122.nuclearisticcore.client;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.client.gui.screens.*;
import kirsan122.nuclearisticcore.client.jei.*;
import kirsan122.nuclearisticcore.common.init.NCBlockItems;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.recipe.*;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class NCJeiPlugin implements IModPlugin {

    private CentrifugeRecipeCategory centrifugeRecipeCategory;
    private CatalyticReformerRecipeCategory catalyticReformerRecipeCategory;
    private OxidationChamberRecipeCategory oxidationChamberRecipeCategory;

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return new ResourceLocation(NuclearisticCore.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();

        centrifugeRecipeCategory = new CentrifugeRecipeCategory(registration.getJeiHelpers().getGuiHelper(), new ItemStack(NCBlockItems.CENTRIFUGE_ITEM.get()));
        catalyticReformerRecipeCategory = new CatalyticReformerRecipeCategory(registration.getJeiHelpers().getGuiHelper(), new ItemStack(NCBlockItems.CATALYTIC_REFORMER_ITEM.get()));
        oxidationChamberRecipeCategory = new OxidationChamberRecipeCategory(registration.getJeiHelpers().getGuiHelper(), new ItemStack(NCBlockItems.OXIDATION_CHAMBER_ITEM.get()));

        allRecipes.clear();

        allRecipes.add(new Test112<>(() -> new CentrifugeRecipeCategory(helper, new ItemStack(NCBlockItems.CENTRIFUGE_ITEM.get()))));

        for (Test112<?> allRecipe : allRecipes) {
            registration.addRecipeCategories(allRecipe.categoryClassName.get());
        }

        registration.addRecipeCategories(new CrusherRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.CRUSHER.get())
        ));

        registration.addRecipeCategories(new GeneratorRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.GENERATOR.get())
        ));

        registration.addRecipeCategories(new MechanicalSintererRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.MECHANICAL_SINTERER.get())
        ));

        registration.addRecipeCategories(new DistillationColumnRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_BASE.get())
        ));

        registration.addRecipeCategories(new ElectrolyzerRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.ELECTROLYZER.get())
        ));

        registration.addRecipeCategories(new FluidCoolerRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.FLUID_COOLER.get())
        ));

        registration.addRecipeCategories(catalyticReformerRecipeCategory);

        registration.addRecipeCategories(new ChemicalMixerRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.CHEMICAL_MIXER.get())
        ));

        registration.addRecipeCategories(new PyrolysisOvenRecipesCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.PYROLYSIS_OVEN.get())
        ));

        registration.addRecipeCategories(centrifugeRecipeCategory);
        registration.addRecipeCategories(oxidationChamberRecipeCategory);
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            RecipeManager rm = level.getRecipeManager();

            for (Test112<?> allRecipe : allRecipes) {
                List<?> recipe = rm.getAllRecipesFor(

                );
                if (!recipe.isEmpty()) {
                    registration.addRecipes(allRecipe.categoryClassName.get().getRecipeType(), recipe);
                }
            }

            registration.addIngredientInfo(
                    new ItemStack(NCBlockItems.AIR_COLLECTOR_ITEM.get()),
                    VanillaTypes.ITEM_STACK,
                    Component.translatable("jei.nuclearisticcore.collecting_air")
            );

            List<CrusherRecipe> crusherRecipes = rm.getAllRecipesFor(NCRecipes.CRUSHER_RECIPE_TYPE.get());
            if (!crusherRecipes.isEmpty()) {
                registration.addRecipes(CrusherRecipeCategory.TYPE, crusherRecipes);
            }
            List<DistillationColumnRecipe> distillationRecipes = rm.getAllRecipesFor(NCRecipes.DISTILLATION_COLUMN_TYPE.get());
            if (!distillationRecipes.isEmpty()) {
                registration.addRecipes(DistillationColumnRecipeCategory.TYPE, distillationRecipes);
            }
            List<MechanicalSintererRecipe> mechanicalSintererRecipes = rm.getAllRecipesFor(NCRecipes.MECHANICAL_SINTERER_TYPE.get());
            if (!mechanicalSintererRecipes.isEmpty()) {
                registration.addRecipes(MechanicalSintererRecipeCategory.TYPE, mechanicalSintererRecipes);
            }
            List<ElectrolyzerRecipe> electrolyzerRecipes = rm.getAllRecipesFor(NCRecipes.ELECTROLYZER_TYPE.get());
            if (!electrolyzerRecipes.isEmpty()) {
                registration.addRecipes(ElectrolyzerRecipeCategory.TYPE, electrolyzerRecipes);
            }

            List<FluidCoolerRecipe> fluidCoolerRecipes = rm.getAllRecipesFor(NCRecipes.FLUID_COOLER_TYPE.get());
            if (!fluidCoolerRecipes.isEmpty()) {
                registration.addRecipes(FluidCoolerRecipeCategory.TYPE, fluidCoolerRecipes);
            }

            List<CatalyticReformerRecipe> catalyticReformerRecipes = rm.getAllRecipesFor(NCRecipes.CATALYTIC_REFORMER_TYPE.get());
            if (!catalyticReformerRecipes.isEmpty()) {
                registration.addRecipes(catalyticReformerRecipeCategory.getRecipeType(), catalyticReformerRecipes);
            }

            List<ChemicalMixerRecipe> chemicalMixerRecipes = rm.getAllRecipesFor(NCRecipes.CHEMICAL_MIXER_TYPE.get());
            if (!chemicalMixerRecipes.isEmpty()) {
                registration.addRecipes(ChemicalMixerRecipeCategory.TYPE, chemicalMixerRecipes);
            }

            List<CentrifugeRecipe> centrifugeRecipes = rm.getAllRecipesFor(NCRecipes.CENTRIFUGE_TYPE.get());
            if (!centrifugeRecipes.isEmpty()) {
                registration.addRecipes(centrifugeRecipeCategory.getRecipeType(), centrifugeRecipes);
            }

            List<PyrolysisRecipe> recipes = new ArrayList<>();
            recipes.addAll(rm.getAllRecipesFor(NCRecipes.FLUID_PYROLYSIS_OVEN_TYPE.get()));
            recipes.addAll(rm.getAllRecipesFor(NCRecipes.SOLID_PYROLYSIS_OVEN_TYPE.get()));
            registration.addRecipes(PyrolysisOvenRecipesCategory.TYPE, recipes);

            List<OxidationChamberRecipe> oxidationChamberRecipes = rm.getAllRecipesFor(NCRecipes.OXIDATION_CHAMBER_TYPE.get());
            if (!oxidationChamberRecipes.isEmpty()) {
                registration.addRecipes(oxidationChamberRecipeCategory.getRecipeType(), oxidationChamberRecipes);
            }

            List<GeneratorRecipe> generatorRecipes = rm.getAllRecipesFor(NCRecipes.GENERATOR_FUEL_TYPE.get());
            if (!generatorRecipes.isEmpty()) {
                List<GeneratorRecipe.FuelEntry> singleEntries = new ArrayList<>();

                for (GeneratorRecipe recipe : generatorRecipes) {
                    for (GeneratorRecipe.FuelEntry entry : recipe.fuelEntries()) {
                        net.minecraft.world.item.crafting.Ingredient ingredient = entry.ingredient();

                        if (ingredient != null && !ingredient.isEmpty()) {
                            boolean hasValidContent = false;
                            try {
                                com.google.gson.JsonElement json = ingredient.toJson();
                                if (json.isJsonObject()) {
                                    com.google.gson.JsonObject obj = json.getAsJsonObject();


                                    if (obj.has("tag")) {
                                        String tagIdStr = obj.get("tag").getAsString();
                                        net.minecraft.resources.ResourceLocation tagId = new net.minecraft.resources.ResourceLocation(tagIdStr);
                                        var tagKey = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, tagId);
                                        var tag = net.minecraftforge.registries.ForgeRegistries.ITEMS.tags().getTag(tagKey);


                                        if (tag != null && !tag.isEmpty()) {
                                            hasValidContent = true;
                                        }
                                    } else if (obj.has("item")) {
                                        hasValidContent = true;
                                    }
                                } else if (json.isJsonArray()) {
                                    for (com.google.gson.JsonElement element : json.getAsJsonArray()) {
                                        if (element.isJsonObject()) {
                                            com.google.gson.JsonObject obj = element.getAsJsonObject();
                                            if (obj.has("tag")) {
                                                String tagIdStr = obj.get("tag").getAsString();
                                                net.minecraft.resources.ResourceLocation tagId = new net.minecraft.resources.ResourceLocation(tagIdStr);
                                                var tagKey = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, tagId);
                                                var tag = net.minecraftforge.registries.ForgeRegistries.ITEMS.tags().getTag(tagKey);
                                                if (tag != null && !tag.isEmpty()) {
                                                    hasValidContent = true;
                                                    break;
                                                }
                                            } else if (obj.has("item")) {
                                                hasValidContent = true;
                                                break;
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                hasValidContent = ingredient.getItems().length > 0;
                            }

                            if (hasValidContent) {
                                singleEntries.add(entry);
                            }
                        }
                    }
                }

                if (!singleEntries.isEmpty()) {
                    registration.addRecipes(GeneratorRecipeCategory.TYPE, singleEntries);
                }
            }

        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.CRUSHER.get()), CrusherRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.GENERATOR.get()), GeneratorRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.ELECTRIC_FURNACE.get()), RecipeTypes.SMELTING);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.ELECTRIC_FURNACE.get()), RecipeTypes.BLASTING);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.ELECTRIC_FURNACE.get()), RecipeTypes.SMOKING);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.MECHANICAL_SINTERER.get()), MechanicalSintererRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_BASE.get()), DistillationColumnRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_SECTION.get()), DistillationColumnRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_TOP.get()), DistillationColumnRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.FLUID_COOLER.get()), FluidCoolerRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.CATALYTIC_REFORMER.get()), catalyticReformerRecipeCategory.getRecipeType());

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.CHEMICAL_MIXER.get()), ChemicalMixerRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.PYROLYSIS_OVEN.get()), PyrolysisOvenRecipesCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.CENTRIFUGE.get()), centrifugeRecipeCategory.getRecipeType());

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.OXIDATION_CHAMBER.get()), oxidationChamberRecipeCategory.getRecipeType());

    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {


        registration.addRecipeClickArea(CrusherScreen.class, 79, 35, 24, 24, CrusherRecipeCategory.TYPE);
        registration.addRecipeClickArea(GeneratorScreen.class, 56, 36, 14, 14, GeneratorRecipeCategory.TYPE);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 79, 34, 24, 17, RecipeTypes.SMELTING);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 79, 34, 24, 17, RecipeTypes.BLASTING);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 79, 34, 24, 17, RecipeTypes.SMOKING);
        registration.addRecipeClickArea(MechanicalSintererScreen.class, 75, 38, 22, 10, MechanicalSintererRecipeCategory.TYPE);
        registration.addRecipeClickArea(DistillationColumnScreen.class, 47, 39, 25, 8, DistillationColumnRecipeCategory.TYPE);
        registration.addRecipeClickArea(ElectrolyzerScreen.class, 29, 32, 42, 8, ElectrolyzerRecipeCategory.TYPE);
        registration.addRecipeClickArea(FluidCoolerScreen.class, 76, 40, 24, 8, FluidCoolerRecipeCategory.TYPE);
        registration.addRecipeClickArea(CatalyticReformerScreen.class, 53, 47, 14, 4, CatalyticReformerRecipeCategory.TYPE);
        registration.addRecipeClickArea(CatalyticReformerScreen.class, 85, 47, 12, 4, CatalyticReformerRecipeCategory.TYPE);
        registration.addRecipeClickArea(ChemicalMixerScreen.class, 68, 43, 52, 17, ChemicalMixerRecipeCategory.TYPE);
        registration.addRecipeClickArea(CentrifugeScreen.class, 26, 13, 20, 28, centrifugeRecipeCategory.getRecipeType());
        registration.addRecipeClickArea(OxidationChamberScreen.class, 80, 34, 22, 7, oxidationChamberRecipeCategory.getRecipeType());

        registration.addGuiContainerHandler(DistillationColumnScreen.class, new DistillationColumnRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(ElectrolyzerScreen.class, new ElectrolyzerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(FluidCoolerScreen.class, new FluidCoolerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(CatalyticReformerScreen.class, new CatalyticReformerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(ChemicalMixerScreen.class, new ChemicalMixerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(PyrolysisOvenScreen.class, new PyrolysisOvenRecipesCategory.GuiHandler());
        registration.addGuiContainerHandler(OxidationChamberScreen.class, new OxidationChamberRecipeCategory.GuiHandler());


        registration.addGuiContainerHandler(CrusherScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull CrusherScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });
        registration.addGuiContainerHandler(ElectricFurnaceScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull ElectricFurnaceScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });
        registration.addGuiContainerHandler(MechanicalSintererScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull MechanicalSintererScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });
        registration.addGuiContainerHandler(ElectrolyzerScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull ElectrolyzerScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });
        registration.addGuiContainerHandler(AirCollectorScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull AirCollectorScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(FluidCoolerScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull FluidCoolerScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(CatalyticReformerScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull CatalyticReformerScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(ChemicalMixerScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull ChemicalMixerScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(GeneratorScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull GeneratorScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(PyrolysisOvenScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull PyrolysisOvenScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(CentrifugeScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull CentrifugeScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });

        registration.addGuiContainerHandler(OxidationChamberScreen.class, new IGuiContainerHandler<>() {
            @Override
            public @NotNull List<Rect2i> getGuiExtraAreas(@NotNull OxidationChamberScreen containerScreen) {
                return guiExtraAreas(containerScreen);
            }
        });
    }

    private static List<Rect2i> guiExtraAreas(UniversalScreen<?> screen) {
        List<Rect2i> areas = new ArrayList<>();

        int btnY = screen.getGuiTop() + GuiData.UPGRADE_AND_CONFIG_BUTTONS_OFFSET;

        if (screen.getMenu().getBlockEntity().isUpgradable()) {
            areas.add(new Rect2i(screen.getGuiLeft() - GuiData.ALL_CONFIG_BUTTONS_W,
                    btnY,
                    GuiData.ALL_CONFIG_BUTTONS_W,
                    GuiData.ALL_CONFIG_BUTTONS_H));

            if (screen.getUpgradeAnimationProgress() > 0.0f) {
                areas.add(new Rect2i(
                        (int) (screen.getGuiLeft() - 82 * screen.getUpgradeAnimationProgress()),
                        screen.getGuiTop() + 4,
                        82,
                        82
                ));
            }
        }
        if (screen.getMenu().getBlockEntity().isSideConfigurable()) {
            areas.add(new Rect2i(screen.getGuiLeft() + screen.getXSize(),
                    btnY,
                    GuiData.ALL_CONFIG_BUTTONS_W,
                    GuiData.ALL_CONFIG_BUTTONS_H));

            if (screen.getConfigAnimationProgress() > 0.0f) {
                areas.add(new Rect2i(
                        screen.getGuiLeft() + screen.getXSize(),
                        screen.getGuiTop() + 4,
                        (int) (75 * screen.getConfigAnimationProgress()),
                        82
                ));
            }
        }
        if (screen.getMenu().getBlockEntity().isRedstoneConfigurable()) {
            int btnX = screen.getGuiLeft() + screen.getXSize();

            areas.add(new Rect2i(
                    btnX,
                    screen.getGuiTop() + 115,
                    GuiData.ALL_CONFIG_BUTTONS_W,
                    GuiData.ALL_CONFIG_BUTTONS_H));
        }
        return areas;
    }
}
