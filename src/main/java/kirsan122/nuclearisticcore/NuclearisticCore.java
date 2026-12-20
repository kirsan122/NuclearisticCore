package kirsan122.nuclearisticcore;

import kirsan122.nuclearisticcore.api.liquid.FluidObject;
import kirsan122.nuclearisticcore.api.liquid.FluidProperties;
import kirsan122.nuclearisticcore.client.gui.screens.*;
import kirsan122.nuclearisticcore.client.model.AntiRadiationHelmetModel;
import kirsan122.nuclearisticcore.client.render.block.ClayBowlRenderer;
import kirsan122.nuclearisticcore.client.render.block.FluidTankRenderer;
import kirsan122.nuclearisticcore.client.render.entity.HeveaBoatRenderer;
import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import kirsan122.nuclearisticcore.common.entity.hevea.behavior.HeveaBoatDispenseBehavior;
import kirsan122.nuclearisticcore.common.init.*;
import kirsan122.nuclearisticcore.common.particle.LatexParticle;
import kirsan122.nuclearisticcore.common.worldgen.feature.AshenCloverFeature;
import kirsan122.nuclearisticcore.datagen.NCItemModelGenerator;
import kirsan122.nuclearisticcore.network.NCPacketHandler;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;


@Mod(NuclearisticCore.MOD_ID)
public class NuclearisticCore {
    public static final String MOD_ID = "nuclearisticcore";

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ASHEN_CLOVER =
            FEATURES.register("ashen_clover", () -> new AshenCloverFeature(NoneFeatureConfiguration.CODEC));

    public NuclearisticCore() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::registerMenusScreens);
        modEventBus.addListener(this::gatherData);

        NCItems.register(modEventBus);
        NCBlocks.register(modEventBus);
        NCFluids.register(modEventBus);
        NCBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        NCMenus.register(modEventBus);
        NCRecipes.RECIPE_TYPES.register(modEventBus);
        NCRecipes.SERIALIZERS.register(modEventBus);
        NCCreativeTabs.register(modEventBus);
        NCParticles.register(modEventBus);
        NCEntities.register(modEventBus);
        NCPlacers.register(modEventBus);
        NCPacketHandler.register();
        FEATURES.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            SteamTurbogeneratorBlockEntity.clearAllParts();
        });

    }

    private void registerMenusScreens(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(NCMenus.CRUSHER_MENU.get(), CrusherScreen::new);
            MenuScreens.register(NCMenus.GENERATOR_MENU.get(), GeneratorScreen::new);
            MenuScreens.register(NCMenus.ELECTRIC_FURNACE_MENU.get(), ElectricFurnaceScreen::new);
            MenuScreens.register(NCMenus.MECHANICAL_SINTERER_MENU.get(), MechanicalSintererScreen::new);
            MenuScreens.register(NCMenus.FLUID_TANK_MENU.get(), FluidTankScreen::new);
            MenuScreens.register(NCMenus.DISTILLATION_COLUMN_MENU.get(), DistillationColumnScreen::new);
            MenuScreens.register(NCMenus.ELECTROLYZER_MENU.get(), ElectrolyzerScreen::new);
            MenuScreens.register(NCMenus.AIR_COLLECTOR_MENU.get(), AirCollectorScreen::new);
            MenuScreens.register(NCMenus.FLUID_COOLER_MENU.get(), FluidCoolerScreen::new);
            MenuScreens.register(NCMenus.CATALYTIC_REFORMER_MENU.get(), CatalyticReformerScreen::new);
            MenuScreens.register(NCMenus.CHEMICAL_MIXER_MENU.get(), ChemicalMixerScreen::new);
            MenuScreens.register(NCMenus.PYROLYSIS_OVEN_MENU.get(), PyrolysisOvenScreen::new);
            MenuScreens.register(NCMenus.CENTRIFUGE_MENU.get(), CentrifugeScreen::new);
            MenuScreens.register(NCMenus.OXIDATION_CHAMBER_MENU.get(), OxidationChamberScreen::new);
            MenuScreens.register(NCMenus.SOLDERING_BENCH_MENU.get(), SolderingBenchScreen::new);
            MenuScreens.register(NCMenus.STEAM_TURBINE_MENU.get(), SteamTurbineScreen::new);
            MenuScreens.register(NCMenus.ENERGY_STORAGE_MENU.get(), EnergyStorageScreen::new);
        });
    }

    private void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new NCItemModelGenerator(packOutput, existingFileHelper));
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(NCParticles.LATEX_DROP.get(), LatexParticle.Provider::new);
        }
        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {

            event.registerLayerDefinition(AntiRadiationHelmetModel.LAYER_LOCATION, AntiRadiationHelmetModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {

            ModelResourceLocation tankItemModelLoc = new ModelResourceLocation(MOD_ID, "fluid_tank", "inventory");
            BakedModel originalModel = event.getModels().get(tankItemModelLoc);

            if (originalModel != null) {

                event.getModels().put(tankItemModelLoc, new BakedModel() {
                    @Override public boolean isCustomRenderer() { return true; }


                    @Override public java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.Direction direction, net.minecraft.util.RandomSource random) { return originalModel.getQuads(state, direction, random); }
                    @Override public boolean useAmbientOcclusion() { return originalModel.useAmbientOcclusion(); }
                    @Override public boolean isGui3d() { return originalModel.isGui3d(); }
                    @Override public boolean usesBlockLight() { return originalModel.usesBlockLight(); }
                    @Override public net.minecraft.client.renderer.texture.TextureAtlasSprite getParticleIcon() { return originalModel.getParticleIcon(); }
                    @Override public net.minecraft.client.renderer.block.model.ItemTransforms getTransforms() { return originalModel.getTransforms(); }
                    @Override public net.minecraft.client.renderer.block.model.ItemOverrides getOverrides() { return originalModel.getOverrides(); }
                });
            }
        }



        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {

            event.registerBlockEntityRenderer(NCBlockEntities.HEVEA_SIGN_BE.get(), SignRenderer::new);
            event.registerBlockEntityRenderer(NCBlockEntities.HEVEA_HANGING_SIGN_BE.get(), HangingSignRenderer::new);
            event.registerBlockEntityRenderer(NCBlockEntities.CLAY_BOWL_BE.get(), ClayBowlRenderer::new);
            event.registerBlockEntityRenderer(NCBlockEntities.FLUID_TANK_BE.get(), FluidTankRenderer::new);

            Sheets.SIGN_MATERIALS.put(NCBlocks.HEVEA_WOOD_TYPE,
                    new Material(Sheets.SIGN_SHEET, new ResourceLocation(MOD_ID, "entity/signs/hevea")));
            Sheets.HANGING_SIGN_MATERIALS.put(
                    NCBlocks.HEVEA_WOOD_TYPE,
                    new Material(Sheets.SIGN_SHEET, new ResourceLocation(MOD_ID, "entity/signs/hanging/hevea"))
            );
            event.registerEntityRenderer(NCEntities.HEVEA_BOAT.get(), context -> new HeveaBoatRenderer(context, false));
            event.registerEntityRenderer(NCEntities.HEVEA_CHEST_BOAT.get(), context -> new HeveaBoatRenderer(context, true));
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                WoodType.register(NCBlocks.HEVEA_WOOD_TYPE);
                ItemProperties.register(NCItems.BATTERY.get(), new ResourceLocation(MOD_ID, "energy"),
                        (stack, level, entity, seed) -> {
                            int currentEnergy = stack.getOrCreateTag().getInt("energy");
                            return (float) currentEnergy / 2000.0f;
                        });
                for (FluidObject fluidObject : NCFluids.ALL_NC_FLUIDS) {

                    if (fluidObject.getBlock() != null) {

                        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> {
                            RenderType finalRenderType;


                            if (fluidObject.renderType == FluidProperties.Render.SOLID) {
                                finalRenderType = RenderType.solid();
                            } else if (fluidObject.renderType == FluidProperties.Render.CUTOUT) {
                                finalRenderType = RenderType.cutout();
                            } else {
                                finalRenderType = RenderType.translucent();
                            }

                            ItemBlockRenderTypes.setRenderLayer(fluidObject.getSource(), finalRenderType);
                            ItemBlockRenderTypes.setRenderLayer(fluidObject.getFlowing(), finalRenderType);
                            ItemBlockRenderTypes.setRenderLayer(fluidObject.getBlock(), finalRenderType);
                        });
                    }
                }
                ItemBlockRenderTypes.setRenderLayer(NCBlocks.ASHEN_CLOVER.get(), RenderType.cutout());
            });
        }

        @SubscribeEvent
        public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {

            event.register((state, level, pos, tintIndex) -> {
                if (level != null && pos != null) {
                    return BiomeColors.getAverageFoliageColor(level, pos);
                }
                return FoliageColor.getDefaultColor();
            }, NCBlocks.HEVEA_LEAVES.get());
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event) {

            event.register((stack, tintIndex) -> FoliageColor.getDefaultColor(), NCBlocks.HEVEA_LEAVES.get());

            for (FluidObject fluidObject : NCFluids.ALL_NC_FLUIDS) {
                if (fluidObject.getBucket() != null) {


                    IClientFluidTypeExtensions clientExtensions = IClientFluidTypeExtensions.of(fluidObject.getType());

                    event.register((itemStack, tintIndex) -> {
                        if (tintIndex == 1) {

                            return clientExtensions.getTintColor();
                        }
                        return -1;
                    }, fluidObject.getBucket());
                }
            }
        }


    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ServerModEvents {

        @SubscribeEvent
        public static void commonSetup(FMLCommonSetupEvent event) {

            event.enqueueWork(() -> {
                DispenserBlock.registerBehavior(NCItems.HEVEA_BOAT.get(),
                        new HeveaBoatDispenseBehavior(NCEntities.HEVEA_BOAT::get, false));

                DispenserBlock.registerBehavior(NCItems.HEVEA_CHEST_BOAT.get(),
                        new HeveaBoatDispenseBehavior(NCEntities.HEVEA_CHEST_BOAT::get, true));
            });
        }
    }
    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class RegistryFixer {

        @SubscribeEvent
        public static void onMissingMappings(MissingMappingsEvent event) {
            var mazutFluid = NCFluids.MAZUT;

            if (mazutFluid.getBlock() != null) {
                event.getMappings(ForgeRegistries.Keys.BLOCKS, MOD_ID).forEach(mapping -> {
                    if (mapping.getKey().getPath().equals("heavy_oil")) {
                        mapping.remap(mazutFluid.getBlock());
                    }
                });
            }

            if (mazutFluid.getBucket() != null) {
                event.getMappings(ForgeRegistries.Keys.ITEMS, MOD_ID).forEach(mapping -> {
                    if (mapping.getKey().getPath().equals("heavy_oil_bucket")) {
                        mapping.remap(mazutFluid.getBucket());
                    }
                });
            }

            event.getMappings(ForgeRegistries.Keys.FLUIDS, MOD_ID).forEach(mapping -> {
                String path = mapping.getKey().getPath();

                if (path.equals("heavy_oil")) {
                    mapping.remap(mazutFluid.getSource());
                }

                else if (path.equals("heavy_oil_flowing")) {
                    mapping.remap(mazutFluid.getFlowing());
                }
            });


            event.getMappings(ForgeRegistries.Keys.FLUID_TYPES, MOD_ID).forEach(mapping -> {
                if (mapping.getKey().getPath().equals("heavy_oil_type")) {
                    mapping.remap(mazutFluid.getType());
                }
            });
        }
    }
}