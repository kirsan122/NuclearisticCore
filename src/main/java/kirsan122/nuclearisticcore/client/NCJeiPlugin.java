package kirsan122.nuclearisticcore.client;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.client.gui.GuiData;
import kirsan122.nuclearisticcore.client.gui.screens.*;
import kirsan122.nuclearisticcore.client.jei.*;
import kirsan122.nuclearisticcore.common.init.NCBlockItems;
import kirsan122.nuclearisticcore.common.init.NCMachineBlocks;
import kirsan122.nuclearisticcore.common.init.NCRecipes;
import kirsan122.nuclearisticcore.common.recipe.DistillationRecipe;
import kirsan122.nuclearisticcore.common.recipe.GeneratorFuelRecipe;
import kirsan122.nuclearisticcore.common.recipe.BasePyrolysisRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public final class NCJeiPlugin implements IModPlugin {
    record MachineEntry<T extends Recipe<C>, C extends Container, S extends AbstractContainerScreen<?>, RC extends UniversalRecipeCategory<T>>(
            RC category,
            RegistryObject<RecipeType<T>> vanillaRecipeType,
            ItemLike icon,
            Class<S> screenClass,
            Rect2i clickArea
    ) {
    }

    private final List<MachineEntry<?, ?, ?, ?>> allMachines = new ArrayList<>();

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return new ResourceLocation(NuclearisticCore.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        allMachines.clear();

        allMachines.add(new MachineEntry<>(
                new CentrifugeRecipeCategory(helper, new ItemStack(NCBlockItems.CENTRIFUGE_ITEM.get())),
                NCRecipes.CENTRIFUGATION,
                NCMachineBlocks.CENTRIFUGE.get(),
                CentrifugeScreen.class,
                new Rect2i(26, 13, 20, 28)                                                              // 5. Клик-зона стрелки
        ));
        allMachines.add(new MachineEntry<>(
                new CatalyticReformerRecipeCategory(helper, new ItemStack(NCBlockItems.CATALYTIC_REFORMER_ITEM.get())),
                NCRecipes.CATALYTIC_REFORMING,
                NCMachineBlocks.CATALYTIC_REFORMER.get(),
                CatalyticReformerScreen.class,
                new Rect2i(53, 47, 14, 4)
        ));
        allMachines.add(new MachineEntry<>(
                new OxidationChamberRecipeCategory(helper, new ItemStack(NCBlockItems.OXIDATION_CHAMBER_ITEM.get())),
                NCRecipes.OXIDATION,
                NCMachineBlocks.OXIDATION_CHAMBER.get(),
                OxidationChamberScreen.class,
                new Rect2i(80, 34, 22, 7)
        ));
        allMachines.add(new MachineEntry<>(
                new CrusherRecipeCategory(helper, new ItemStack(NCBlockItems.CRUSHER_ITEM.get())),
                NCRecipes.CRUSHING,
                NCMachineBlocks.CRUSHER.get(),
                CrusherScreen.class,
                new Rect2i(79, 35, 24, 24)
        ));
        allMachines.add(new MachineEntry<>(
                new MechanicalSintererRecipeCategory(helper, new ItemStack(NCBlockItems.MECHANICAL_SINTERER_ITEM.get())),
                NCRecipes.SINTERING,
                NCMachineBlocks.MECHANICAL_SINTERER.get(),
                MechanicalSintererScreen.class,
                new Rect2i(75, 38, 22, 10)
        ));
        allMachines.add(new MachineEntry<>(
                new ElectrolyzerRecipeCategory(helper, new ItemStack(NCBlockItems.ELECTROLYZER_ITEM.get())),
                NCRecipes.ELECTROLYSIS,
                NCMachineBlocks.ELECTROLYZER.get(),
                ElectrolyzerScreen.class,
                new Rect2i(29, 32, 42, 8)
        ));
        allMachines.add(new MachineEntry<>(
                new FluidCoolerRecipeCategory(helper, new ItemStack(NCBlockItems.FLUID_COOLER_ITEM.get())),
                NCRecipes.FLUID_COOLING,
                NCMachineBlocks.FLUID_COOLER.get(),
                FluidCoolerScreen.class,
                new Rect2i(76, 40, 24, 8)
        ));
        allMachines.add(new MachineEntry<>(
                new ChemicalMixerRecipeCategory(helper, new ItemStack(NCBlockItems.CHEMICAL_MIXER_ITEM.get())),
                NCRecipes.CHEMICAL_MIXING,
                NCMachineBlocks.CHEMICAL_MIXER.get(),
                ChemicalMixerScreen.class,
                new Rect2i(68, 43, 52, 17)
        ));
        allMachines.add(new MachineEntry<>(
                new SolderingBenchRecipeCategory(helper, new ItemStack(NCBlockItems.SOLDERING_BENCH_ITEM.get())),
                NCRecipes.SOLDERING,
                NCMachineBlocks.SOLDERING_BENCH.get(),
                SolderingBenchScreen.class,
                new Rect2i(80, 38, 30, 8)
        ));

        for (MachineEntry<?, ?, ?, ?> entry : allMachines) {
            registration.addRecipeCategories(entry.category());
        }

        registration.addRecipeCategories(new GeneratorRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.GENERATOR.get())
        ));
        registration.addRecipeCategories(new DistillationColumnRecipeCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_BASE.get())
        ));
        registration.addRecipeCategories(new PyrolysisOvenRecipesCategory(
                registration.getJeiHelpers().getGuiHelper(),
                new ItemStack(NCMachineBlocks.PYROLYSIS_OVEN.get())
        ));

    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            RecipeManager rm = level.getRecipeManager();

            for (MachineEntry<?, ?, ?, ?> entry : allMachines) {
                registerMachineRecipes(registration, rm, entry);
            }

            registration.addIngredientInfo(
                    new ItemStack(NCBlockItems.AIR_COLLECTOR_ITEM.get()),
                    VanillaTypes.ITEM_STACK,
                    Component.translatable("jei.nuclearisticcore.collecting_air")
            );

            List<DistillationRecipe> distillationRecipes = rm.getAllRecipesFor(NCRecipes.DISTILLATION.get());
            if (!distillationRecipes.isEmpty()) {
                registration.addRecipes(DistillationColumnRecipeCategory.TYPE, distillationRecipes);
            }

            List<BasePyrolysisRecipe> recipes = new ArrayList<>();
            recipes.addAll(rm.getAllRecipesFor(NCRecipes.FLUID_PYROLYSIS.get()));
            recipes.addAll(rm.getAllRecipesFor(NCRecipes.SOLID_PYROLYSIS.get()));
            registration.addRecipes(PyrolysisOvenRecipesCategory.TYPE, recipes);

            List<GeneratorFuelRecipe> generatorRecipes = rm.getAllRecipesFor(NCRecipes.GENERATOR_FUEL_TYPE.get());
            if (!generatorRecipes.isEmpty()) {
                List<GeneratorFuelRecipe.FuelEntry> singleEntries = new ArrayList<>();

                for (GeneratorFuelRecipe recipe : generatorRecipes) {
                    for (GeneratorFuelRecipe.FuelEntry entry : recipe.fuelEntries()) {
                        Ingredient ingredient = entry.ingredient();
                        if (ingredient != null && !ingredient.isEmpty() && ingredient.getItems().length > 0) {
                            singleEntries.add(entry);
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

        for (MachineEntry<?, ?, ?, ?> entry : allMachines) {
            registration.addRecipeCatalyst(
                    new ItemStack(entry.icon),
                    entry.category().getRecipeType()
            );
        }
        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.GENERATOR.get()), GeneratorRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.ELECTRIC_FURNACE.get()), RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.ELECTRIC_FURNACE.get()), RecipeTypes.BLASTING);
        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.ELECTRIC_FURNACE.get()), RecipeTypes.SMOKING);


        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_BASE.get()), DistillationColumnRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_SECTION.get()), DistillationColumnRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.DISTILLATION_COLUMN_TOP.get()), DistillationColumnRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(NCMachineBlocks.PYROLYSIS_OVEN.get()), PyrolysisOvenRecipesCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {

        for (MachineEntry<?, ?, ?, ?> entry : allMachines) {
            registerMachineClickArea(registration, entry);
        }

        registration.addRecipeClickArea(GeneratorScreen.class, 56, 36, 14, 14, GeneratorRecipeCategory.TYPE);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 79, 34, 24, 17, RecipeTypes.SMELTING);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 79, 34, 24, 17, RecipeTypes.BLASTING);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 79, 34, 24, 17, RecipeTypes.SMOKING);
        registration.addRecipeClickArea(DistillationColumnScreen.class, 47, 39, 25, 8, DistillationColumnRecipeCategory.TYPE);

        registration.addGuiContainerHandler(DistillationColumnScreen.class, new DistillationColumnRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(ElectrolyzerScreen.class, new ElectrolyzerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(FluidCoolerScreen.class, new FluidCoolerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(CatalyticReformerScreen.class, new CatalyticReformerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(ChemicalMixerScreen.class, new ChemicalMixerRecipeCategory.GuiHandler());
        registration.addGuiContainerHandler(PyrolysisOvenScreen.class, new PyrolysisOvenRecipesCategory.GuiHandler());
        registration.addGuiContainerHandler(OxidationChamberScreen.class, new OxidationChamberRecipeCategory.GuiHandler());


        registration.addGuiContainerHandler(UniversalScreen.class, func_312());
    }

    static <T extends UniversalScreen<?>> IGuiContainerHandler<T> func_312() {
        return new IGuiContainerHandler<T>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(T screen) {
                return guiExtraAreas(screen);
            }
        };
    }

    static List<Rect2i> guiExtraAreas(UniversalScreen<?> screen) {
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

    static <T extends Recipe<C>, C extends Container, S extends AbstractContainerScreen<?>> void registerMachineRecipes(
            IRecipeRegistration registration,
            RecipeManager rm,
            MachineEntry<T, C, S, ?> entry
    ) {
        List<T> recipes = rm.getAllRecipesFor(entry.vanillaRecipeType().get());
        if (!recipes.isEmpty()) {
            registration.addRecipes(entry.category().getRecipeType(), recipes);
        }
    }

    static <T extends Recipe<C>, C extends Container, S extends AbstractContainerScreen<?>> void registerMachineClickArea(
            IGuiHandlerRegistration registration,
            MachineEntry<T, C, S, ?> entry
    ) {
        if (entry.clickArea() != null) {
            Rect2i area = entry.clickArea();
            registration.addRecipeClickArea(
                    entry.screenClass(),
                    area.getX(), area.getY(), area.getWidth(), area.getHeight(),
                    entry.category().getRecipeType()
            );
        }
    }
}
