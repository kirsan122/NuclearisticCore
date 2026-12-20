package kirsan122.nuclearisticcore.common.init;

import kirsan122.nuclearisticcore.NuclearisticCore;
import kirsan122.nuclearisticcore.common.blockEntity.ClayBowlBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.FluidTankBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.hevea.HeveaHangingSignBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.hevea.HeveaSignBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.machines.*;
import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.distillation_column.DistillationColumnBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.distillation_column.DistillationComponentBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamTurbogeneratorBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.machines.multiblock.steam_turbine.SteamValveBlockEntity;
import kirsan122.nuclearisticcore.common.blockEntity.transportation.CableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class NCBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, NuclearisticCore.MOD_ID);

    public static final RegistryObject<BlockEntityType<CrusherBlockEntity>> CRUSHER_BE =
            register("crusher_be",
                    () -> BlockEntityType.Builder.of(CrusherBlockEntity::new, NCMachineBlocks.CRUSHER.get()).build(null));
    public static final RegistryObject<BlockEntityType<GeneratorBlockEntity>> GENERATOR_BE =
            register("generator_be", () -> BlockEntityType.Builder.of(GeneratorBlockEntity::new,
                    NCMachineBlocks.GENERATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<ClayBowlBlockEntity>> CLAY_BOWL_BE =
            register("clay_bowl_be", () ->
                    BlockEntityType.Builder.of(ClayBowlBlockEntity::new, NCBlocks.CLAY_BOWL.get()).build(null));

    public static final RegistryObject<BlockEntityType<CableBlockEntity>> CABLE_TYPE =
            register("cable_be", () ->
                    BlockEntityType.Builder.of(CableBlockEntity::new, NCBlocks.COPPER_CABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<HeveaSignBlockEntity>> HEVEA_SIGN_BE = register("hevea_sign_be",
            () -> BlockEntityType.Builder.of(HeveaSignBlockEntity::new,
                    NCBlocks.HEVEA_SIGN.get(), NCBlocks.HEVEA_WALL_SIGN.get()).build(null));

    public static final RegistryObject<BlockEntityType<HeveaHangingSignBlockEntity>> HEVEA_HANGING_SIGN_BE = register("hevea_hanging_sign_be",
            () -> BlockEntityType.Builder.of(HeveaHangingSignBlockEntity::new,
                    NCBlocks.HEVEA_HANGING_SIGN.get(), NCBlocks.HEVEA_WALL_HANGING_SIGN.get()).build(null));

    public static final RegistryObject<BlockEntityType<ElectricFurnaceBlockEntity>> ELECTRIC_FURNACE_BE =
            register("electric_furnace_be", () -> BlockEntityType.Builder.of(ElectricFurnaceBlockEntity::new,
                    NCMachineBlocks.ELECTRIC_FURNACE.get()).build(null));

    public static final RegistryObject<BlockEntityType<MechanicalSintererBlockEntity>> MECHANICAL_SINTERER_BE =
            register("mechanical_sinterer_be", () -> BlockEntityType.Builder.of(MechanicalSintererBlockEntity::new,
                    NCMachineBlocks.MECHANICAL_SINTERER.get()).build(null));

    public static final RegistryObject<BlockEntityType<FluidTankBlockEntity>> FLUID_TANK_BE =
            register("fluid_tank_be", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                        return new FluidTankBlockEntity(NCMachineBlocks.FLUID_TANK.get().maxCapacity, pos, state);
                    }, NCMachineBlocks.FLUID_TANK.get()).build(null));

    public static final RegistryObject<BlockEntityType<DistillationColumnBlockEntity>> DISTILLATION_COLUMN_BE =
            register("distillation_column_base", () ->
                    BlockEntityType.Builder.of(DistillationColumnBlockEntity::new,
                            NCMachineBlocks.DISTILLATION_COLUMN_BASE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<DistillationComponentBlockEntity>> DISTILLATION_COMPONENT_BE =
            register("distillation_component", () ->
                    BlockEntityType.Builder.of(DistillationComponentBlockEntity::new,
                            NCMachineBlocks.DISTILLATION_COLUMN_SECTION.get(),
                            NCMachineBlocks.DISTILLATION_COLUMN_TOP.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<ElectrolyzerBlockEntity>> ELECTROLYZER_BE =
            register("electrolyzer_be", () ->
                    BlockEntityType.Builder.of(ElectrolyzerBlockEntity::new,
                            NCMachineBlocks.ELECTROLYZER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<AirCollectorBlockEntity>> AIR_COLLECTOR_BE =
            register("air_collector_be", () ->
                    BlockEntityType.Builder.of(AirCollectorBlockEntity::new,
                            NCMachineBlocks.AIR_COLLECTOR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<FluidCoolerBlockEntity>> FLUID_COOLER_BE =
            register("fluid_cooler_be", () ->
                    BlockEntityType.Builder.of(FluidCoolerBlockEntity::new,
                            NCMachineBlocks.FLUID_COOLER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<CatalyticReformerBlockEntity>> CATALYTIC_REFORMER_BE =
            register("catalytic_reformer_be", () ->
                    BlockEntityType.Builder.of(CatalyticReformerBlockEntity::new,
                            NCMachineBlocks.CATALYTIC_REFORMER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<ChemicalMixerBlockEntity>> CHEMICAL_MIXER_BE =
            register("chemical_mixer_be", () ->
                    BlockEntityType.Builder.of(ChemicalMixerBlockEntity::new,
                            NCMachineBlocks.CHEMICAL_MIXER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<PyrolysisOvenBlockEntity>> PYROLYSIS_OVEN_BE =
            register("pyrolysis_oven_be", () ->
                    BlockEntityType.Builder.of(PyrolysisOvenBlockEntity::new,
                            NCMachineBlocks.PYROLYSIS_OVEN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<CentrifugeBlockEntity>> CENTRIFUGE_BE =
            register("centrifuge_be", () ->
                    BlockEntityType.Builder.of(CentrifugeBlockEntity::new,
                            NCMachineBlocks.CENTRIFUGE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<OxidationChamberBlockEntity>> OXIDATION_CHAMBER_BE =
            register("oxidation_chamber_be", () ->
                    BlockEntityType.Builder.of(OxidationChamberBlockEntity::new,
                            NCMachineBlocks.OXIDATION_CHAMBER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SolderingBenchBlockEntity>> SOLDERING_BENCH_BE =
            register("soldering_bench_be", () ->
                    BlockEntityType.Builder.of(SolderingBenchBlockEntity::new,
                            NCMachineBlocks.SOLDERING_BENCH.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SteamTurbogeneratorBlockEntity>> STEAM_TURBOGENERATOR_BE =
            register("steam_turbogenerator_be", () ->
                    BlockEntityType.Builder.of(SteamTurbogeneratorBlockEntity::new,
                            NCMachineBlocks.STEAM_TURBOGENERATOR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SteamValveBlockEntity>> STEAM_VALVE_BE =
            register("steam_valve_be", () ->
                    BlockEntityType.Builder.of(SteamValveBlockEntity::new,
                            NCMachineBlocks.STEAM_VALVE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<EnergyStorageBlockEntity>> ENERGY_STORAGE_BE =
            register("energy_storage_be", () ->
                    BlockEntityType.Builder.of(EnergyStorageBlockEntity::new,
                            NCMachineBlocks.ENERGY_STORAGE.get()
                    ).build(null));

    private static <T extends BlockEntityType<?>> RegistryObject<T> register(String name, Supplier<T> supplier) {
        return BLOCK_ENTITIES.register(name, supplier);
    }
}
