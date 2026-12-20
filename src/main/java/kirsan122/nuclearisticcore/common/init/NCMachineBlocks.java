package kirsan122.nuclearisticcore.common.init;

import kirsan122.nuclearisticcore.common.block.FluidTankBlock;
import kirsan122.nuclearisticcore.common.block.machines.*;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.distillation_column.DistillationColumnBaseBlock;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.distillation_column.DistillationComponentBlock;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.distillation_column.DistillationComponentBlockType;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine.SteamTurbineCasingBlock;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine.SteamTurbineRotorBlock;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine.SteamTurbogeneratorBlock;
import kirsan122.nuclearisticcore.common.block.machines.multiblock.steam_turbine.SteamValveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

import static kirsan122.nuclearisticcore.common.init.NCBlocks.register;

public class NCMachineBlocks {
    static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 6.0F).sound(SoundType.METAL);
    }

    public static final RegistryObject<Block> CRUSHER = register("crusher",
            () -> new CrusherBlock(props()));

    public static final RegistryObject<Block> GENERATOR = register("generator",
            () -> new GeneratorBlock(props()));

    public static final RegistryObject<Block> ELECTRIC_FURNACE = register("electric_furnace",
            () -> new ElectricFurnaceBlock(props()));

    public static final RegistryObject<Block> MECHANICAL_SINTERER = register("mechanical_sinterer",
            () -> new MechanicalSintererBlock(props()));

    public static final RegistryObject<Block> DISTILLATION_COLUMN_BASE = register("distillation_column_base",
            () -> new DistillationColumnBaseBlock(props().strength(4.5F, 6.0F).noOcclusion()));

    public static final RegistryObject<Block> DISTILLATION_COLUMN_SECTION = register("distillation_column_section",
            () -> new DistillationComponentBlock(DistillationComponentBlockType.SECTION, BlockBehaviour.Properties.copy(DISTILLATION_COLUMN_BASE.get())));

    public static final RegistryObject<Block> DISTILLATION_COLUMN_TOP = register("distillation_column_top",
            () -> new DistillationComponentBlock(DistillationComponentBlockType.TOP, BlockBehaviour.Properties.copy(DISTILLATION_COLUMN_BASE.get())));

    public static final RegistryObject<FluidTankBlock> FLUID_TANK = NCBlocks.BLOCKS.register("fluid_tank",
            () -> new FluidTankBlock(10000, BlockBehaviour.Properties.copy(Blocks.WHITE_STAINED_GLASS).strength(3.0F, 5.0F)));

    public static final RegistryObject<Block> ELECTROLYZER = register("electrolyzer",
            () -> new ElectrolyzerBlock(props().noOcclusion()));

    public static final RegistryObject<Block> AIR_COLLECTOR = register("air_collector",
            () -> new AirCollectorBlock(props()));

    public static final RegistryObject<Block> FLUID_COOLER = register("fluid_cooler",
            () -> new FluidCoolerBlock(props()));

    public static final RegistryObject<Block> CATALYTIC_REFORMER = register("catalytic_reformer",
            () -> new CatalyticReformerBlock(props()));

    public static final RegistryObject<Block> CHEMICAL_MIXER = register("chemical_mixer",
            () -> new ChemicalMixerBlock(props()));

    public static final RegistryObject<Block> PYROLYSIS_OVEN = register("pyrolysis_oven",
            () -> new PyrolysisOvenBlock(props()));

    public static final RegistryObject<Block> CENTRIFUGE = register("centrifuge",
            () -> new CentrifugeBlock(props()));

    public static final RegistryObject<Block> OXIDATION_CHAMBER = register("oxidation_chamber",
            () -> new OxidationChamberBlock(props()));

    public static final RegistryObject<Block> SOLDERING_BENCH = register("soldering_bench",
            () -> new SolderingBenchBlock(props()));

    public static final RegistryObject<Block> STEAM_TURBINE_CASING = register("steam_turbine_casing",
            () -> new SteamTurbineCasingBlock(props()));

    public static final RegistryObject<Block> STEAM_VALVE = register("steam_valve",
            () -> new SteamValveBlock(props()));

    public static final RegistryObject<Block> STEAM_TURBINE_ROTOR = register("steam_turbine_rotor",
            () -> new SteamTurbineRotorBlock(props()));

    public static final RegistryObject<Block> STEAM_TURBOGENERATOR = register("steam_turbogenerator",
            () -> new SteamTurbogeneratorBlock(props()));

    public static final RegistryObject<Block> ENERGY_STORAGE = register("energy_storage",
            () -> new EnergyStorageBlock(1000000, 500, props()));

    static void r() {}
}
