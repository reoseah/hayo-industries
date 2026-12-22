package hayo;

import com.mojang.serialization.MapCodec;
import hayo.energy.item.*;
import hayo.features.ChemfuelFluid;
import hayo.features.WrenchItem;
import hayo.features.cable.CableBlock;
import hayo.features.config.HayoConfig;
import hayo.features.energy_storage.*;
import hayo.features.fluid_stack.FluidDrainingRecipe;
import hayo.features.fluid_stack.FluidFillingRecipe;
import hayo.features.generator.GeneratorBlock;
import hayo.features.generator.GeneratorBlockEntity;
import hayo.features.generator.GeneratorMenu;
import hayo.features.geothermal_generator.GeothermalGeneratorBlock;
import hayo.features.geothermal_generator.GeothermalGeneratorBlockEntity;
import hayo.features.geothermal_generator.GeothermalGeneratorMenu;
import hayo.features.nether_station.NetherStationPiece;
import hayo.features.nether_station.NetherStationStructure;
import hayo.features.processing_machine.SlotConfiguration;
import hayo.features.processing_machine.SlotConfigurationUpgradeItem;
import hayo.features.processing_machine.classic.*;
import hayo.features.processing_machine.matter_generator.MatterGeneratingRecipe;
import hayo.features.processing_machine.matter_generator.MatterGeneratorBlock;
import hayo.features.processing_machine.matter_generator.MatterGeneratorBlockEntity;
import hayo.features.processing_machine.matter_generator.MatterGeneratorMenu;
import hayo.features.processing_machine.solid_fluid_reactor.SolidFluidReactingRecipe;
import hayo.features.processing_machine.solid_fluid_reactor.SolidFluidReactorBlock;
import hayo.features.processing_machine.solid_fluid_reactor.SolidFluidReactorBlockEntity;
import hayo.features.processing_machine.solid_fluid_reactor.SolidFluidReactorMenu;
import hayo.features.rubber_tree.ResinProducingLogBlock;
import hayo.features.rubber_tree.RubberFoliagePlacer;
import hayo.features.rubber_tree.RubberLeavesBlock;
import hayo.features.solar_panel.SolarPanelBlock;
import hayo.features.solar_panel.SolarPanelBlockEntity;
import hayo.shared.item.HayoBlockItem;
import hayo.shared.item.SimpleElectricItem;
import hayo.shared.item.UpgradeItem;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static net.minecraft.world.item.Items.BUCKET;
import static net.minecraft.world.level.block.Blocks.leavesProperties;
import static net.minecraft.world.level.block.Blocks.logProperties;

// TODO: creative generator/energy storage/sink with statistics
// TODO: creative/modpack-endgame-thing machine upgrade
// FIXME: geothermal generator stays lit forever
// FIXME: geothermal generator doesn't persist some data
// IDEA: optionally process ores into "pastes" + a nugget + toxic sludge
//  - use an Ore Washer with a tank for water + perhaps slots like Yttr centrifuge
//  - toxic sludge can be washed again to get Stone Dust
//  - pastes can be smelted into corresponding ingot (for metals) or dust (coal, diamond)
// TODO: simplify RRV code, no need to mutate slots
public class Hayo {
    public static final String MOD_ID = "hayo";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final CreativeModeTab TAB = FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.hayo"))
            .icon(() -> new ItemStack(Blocks.ELECTRIC_FURNACE))
            .displayItems(Hayo.Items::generateDisplayItems)
            .build();

    public static final TreeGrower RUBBER_TREE = new TreeGrower(
            WeightedList.of(resourceKey(Registries.FEATURE, "rubber_tree")),
            WeightedList.of(),
            WeightedList.of(),
            resourceKey(Registries.FEATURE, "rubber_tree"));

    public static final ResourceKey<LootTable> NETHER_STATION_CHEST = resourceKey(Registries.LOOT_TABLE, "chests/nether_station");

    public static void initialize() {
        HayoConfig.createOrLoad();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), TAB);

        Blocks.initialize();
        Components.initialize();
        Items.initialize();
        BlockEntityTypes.initialize();
        Fluids.initialize();
        MenuTypes.initialize();
        FoliagePlacerTypes.initialize();
        RecipeTypes.initialize();
        RecipeSerializers.initialize();
        StructureTypes.initialize();
        StructurePieceTypes.initialize();
        SoundEvents.initialize();
        PacketPayloads.initialize();

        BiomeModifications.create(id("rubber_tree_patch")).add(
                ModificationPhase.ADDITIONS,
                BiomeSelectors.tag(BiomeTags.IS_FOREST)
                        .or(BiomeSelectors.tag(BiomeTags.IS_TAIGA))
                        .or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE))
                        .or(BiomeSelectors.includeByKey(Biomes.SWAMP)),
                (_, modificationCtx) -> {
                    var feature = resourceKey(Registries.PLACED_FEATURE, "rubber_tree_patch");
                    modificationCtx.getGenerationSettings()
                            .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature);
                }
        );
        ServerPlayConnectionEvents.JOIN.register(HayoConfig::handleServerJoinEvent);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static <T> ResourceKey<T> resourceKey(ResourceKey<? extends Registry<T>> registryKey, String path) {
        return ResourceKey.create(registryKey, id(path));
    }

    public static class Blocks {
        private static final BlockBehaviour.Properties MACHINE_PROPS = BlockBehaviour.Properties.of().strength(5F).sound(BlockSoundSets.METAL).mapColor(MapColor.METAL);
        private static final BlockBehaviour.Properties LIT_MACHINE_PROPS = BlockBehaviour.Properties.of().strength(5F).sound(BlockSoundSets.METAL).mapColor(MapColor.METAL).lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 11 : 0);

        public static final Block ELECTRIC_FURNACE = register("electric_furnace", ElectricFurnaceBlock::new, LIT_MACHINE_PROPS);
        public static final Block MACERATOR = register("macerator", MaceratorBlock::new, LIT_MACHINE_PROPS);
        public static final Block COMPRESSOR = register("compressor", CompressorBlock::new, LIT_MACHINE_PROPS);
        public static final Block EXTRACTOR = register("extractor", ExtractorBlock::new, LIT_MACHINE_PROPS);
        public static final Block MATTER_GENERATOR = register("matter_generator", MatterGeneratorBlock::new, LIT_MACHINE_PROPS);
        public static final Block SOLID_FLUID_REACTOR = register("solid_fluid_reactor", SolidFluidReactorBlock::new, LIT_MACHINE_PROPS);

        public static final Block GENERATOR = register("generator", GeneratorBlock::new, LIT_MACHINE_PROPS);
        public static final Block GEOTHERMAL_GENERATOR = register("geothermal_generator", GeothermalGeneratorBlock::new, LIT_MACHINE_PROPS);
        public static final Block SOLAR_PANEL = register("solar_panel", SolarPanelBlock::new, BlockBehaviour.Properties.of().strength(5F).sound(BlockSoundSets.METAL).mapColor(MapColor.COLOR_BLUE));

        public static final Block BATBOX = register("batbox", BatboxBlock::new, BlockBehaviour.Properties.of().strength(5F).sound(BlockSoundSets.WOOD).mapColor(MapColor.WOOD));
        public static final Block MFE = register("mfe", MfeBlock::new, MACHINE_PROPS);
        public static final Block MFSU = register("mfsu", MfsuBlock::new, MACHINE_PROPS);

        public static final CableBlock POWER_CABLE = register("power_cable", properties -> new CableBlock(32, 2, properties), BlockBehaviour.Properties.of().strength(.5F, 3).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
        public static final CableBlock HEAVY_POWER_CABLE = register("heavy_power_cable", properties -> new CableBlock(128, 3, properties), BlockBehaviour.Properties.of().strength(.75F, 6).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
        public static final CableBlock ENERGY_BUS = register("energy_bus", properties -> new CableBlock(512, 5, properties), BlockBehaviour.Properties.of().strength(1F, 15).sound(BlockSoundSets.METAL).pushReaction(PushReaction.POPPED));

        public static final Block RUBBER_LOG = register("rubber_log", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.PODZOL, BlockSoundSets.WOOD));
        public static final Block RESIN_PRODUCING_RUBBER_LOG = register("resin_producing_rubber_log", ResinProducingLogBlock::new, BlockBehaviour.Properties.of().randomTicks().instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
        public static final Block RUBBER_WOOD = register("rubber_wood", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.WOOD, BlockSoundSets.WOOD));
        public static final Block STRIPPED_RUBBER_LOG = register("stripped_rubber_log", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.WOOD, BlockSoundSets.WOOD));
        public static final Block STRIPPED_RUBBER_WOOD = register("stripped_rubber_wood", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.WOOD, BlockSoundSets.WOOD));
        public static final Block RUBBER_LEAVES = register("rubber_leaves", properties -> new RubberLeavesBlock(0.01F, properties), leavesProperties(BlockSoundSets.GRASS));
        public static final Block RUBBER_SAPLING = register("rubber_sapling", properties -> new SaplingBlock(RUBBER_TREE, properties), BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));

        public static final BlockBehaviour.Properties RUBBER_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
        public static final Block RUBBER_PLANKS = register("rubber_planks", Block::new, RUBBER_PROPERTIES);
        public static final Block RUBBER_STAIRS = register("rubber_stairs", props -> new StairBlock(RUBBER_PLANKS.defaultBlockState(), props), RUBBER_PROPERTIES);
        public static final Block RUBBER_SLAB = register("rubber_slab", SlabBlock::new, RUBBER_PROPERTIES);
        public static final Block RUBBER_DOOR = register("rubber_door", props -> new DoorBlock(BlockSetType.DEFAULT_WOOD, props), BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));

        public static final Block MACHINE_BLOCK = register("machine_block", Block::new, MACHINE_PROPS);
        public static final Block ADVANCED_MACHINE_BLOCK = register("advanced_machine_block", Block::new, BlockBehaviour.Properties.of().strength(15F).sound(BlockSoundSets.METAL).mapColor(MapColor.METAL));
        public static final Block REFINED_IRON_BLOCK = register("refined_iron_block", Block::new, BlockBehaviour.Properties.of().strength(3F).sound(BlockSoundSets.METAL).mapColor(MapColor.METAL));
        public static final Block SILICON_BRONZE_BLOCK = register("silicon_bronze_block", Block::new, BlockBehaviour.Properties.of().strength(3F, 15F).sound(BlockSoundSets.METAL).mapColor(MapColor.COLOR_ORANGE));
        public static final Block RAW_SILICON_BLOCK = register("raw_silicon_block", Block::new, BlockBehaviour.Properties.of().strength(3F).mapColor(MapColor.COLOR_BLACK));

        public static final Block CHIPBOARD = register("chipboard", Block::new, BlockBehaviour.Properties.of().strength(3F).sound(BlockSoundSets.WOOD).mapColor(MapColor.WOOD));
        public static final Block CHIPBOARD_DOOR = register("chipboard_door", props -> new DoorBlock(BlockSetType.DEFAULT_WOOD, props), BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));

        private static final BlockBehaviour.Properties REINFORCED_BLOCKS = BlockBehaviour.Properties.of().strength(3F, 30F).sound(BlockSoundSets.STONE).mapColor(MapColor.DEEPSLATE);
        public static final Block REINFORCED_STONE = register("reinforced_stone", Block::new, REINFORCED_BLOCKS);
        public static final Block GLAZED_REINFORCED_STONE = register("glazed_reinforced_stone", Block::new, REINFORCED_BLOCKS);
        public static final Block REINFORCED_GLASS = register("reinforced_glass", TransparentBlock::new, BlockBehaviour.Properties.of().strength(3F, 20F).noOcclusion().sound(BlockSoundSets.GLASS));
        public static final Block REINFORCED_STONE_STAIRS = register("reinforced_stone_stairs", props -> new StairBlock(REINFORCED_STONE.defaultBlockState(), props), REINFORCED_BLOCKS);
        public static final Block REINFORCED_STONE_SLAB = register("reinforced_stone_slab", SlabBlock::new, REINFORCED_BLOCKS);
        public static final Block REINFORCED_DOOR = register("reinforced_door", props -> new DoorBlock(BlockSetType.IRON, props), BlockBehaviour.Properties.of().strength(3F, 20F).noOcclusion().sound(BlockSoundSets.STONE).mapColor(MapColor.DEEPSLATE));
        public static final Block REINFORCED_TRAPDOOR = register("reinforced_trapdoor", props -> new TrapDoorBlock(BlockSetType.IRON, props), BlockBehaviour.Properties.of().strength(3F, 20F).noOcclusion().sound(BlockSoundSets.STONE).mapColor(MapColor.DEEPSLATE));

        public static final Block CHEMFUEL = register(
                "chemfuel",
                properties -> new LiquidBlock(Fluids.CHEMFUEL, properties),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_ORANGE)
                        .replaceable()
                        .noCollision()
                        .strength(100.0F)
                        .pushReaction(PushReaction.POPPED)
                        .noLootTable()
                        .liquid()
        );

        public static void initialize() {
            BlockTransformerHelper.registerStripping(RUBBER_LOG, STRIPPED_RUBBER_LOG);
            BlockTransformerHelper.registerStripping(RUBBER_WOOD, STRIPPED_RUBBER_WOOD);

            FlammableBlockRegistry.getDefaultInstance().add(Blocks.CHEMFUEL, 60, 5);
        }

        private static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> constructor, BlockBehaviour.Properties properties) {
            var key = resourceKey(Registries.BLOCK, name);
            return Registry.register(BuiltInRegistries.BLOCK, key, constructor.apply(properties.setId(key)));
        }
    }

    public static class HBlockTags {
        public static final TagKey<Block> WRENCH_MINEABLE = TagKey.create(Registries.BLOCK, id("mineable/wrench"));
        public static final TagKey<Block> CHAINSAW_MINEABLE = TagKey.create(Registries.BLOCK, id("mineable/chainsaw"));
        public static final TagKey<Block> DRILL_MINEABLE = TagKey.create(Registries.BLOCK, id("mineable/drill"));

        public static final TagKey<Block> ROTATABLE_WITH_WRENCH = TagKey.create(Registries.BLOCK, id("rotatable_with_wrench"));
    }

    public static class Components {
        public static final DataComponentType<Integer> DAMAGE_REDUCTION = register("damage_reduction",
                DataComponentType.<Integer>builder()
                        .persistent(ExtraCodecs.intRange(0, 100))
                        .networkSynchronized(ByteBufCodecs.VAR_INT));

        public static final DataComponentType<SlotConfiguration> SLOT_ACCESS = register("slot_access",
                DataComponentType.<SlotConfiguration>builder()
                        .persistent(SlotConfiguration.CODEC)
                        .networkSynchronized(SlotConfiguration.STREAM_CODEC));

        public static <T> DataComponentType<T> register(String name, DataComponentType.Builder<T> builder) {
            return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id(name), builder.build());
        }

        public static void initialize() {
        }
    }

    public static class Items {
        public static final Item ELECTRIC_FURNACE = registerBlock(Blocks.ELECTRIC_FURNACE);
        public static final Item MACERATOR = registerBlock(Blocks.MACERATOR);
        public static final Item COMPRESSOR = registerBlock(Blocks.COMPRESSOR);
        public static final Item EXTRACTOR = registerBlock(Blocks.EXTRACTOR);
        public static final Item MATTER_GENERATOR = registerBlock(Blocks.MATTER_GENERATOR, new Item.Properties().rarity(Rarity.EPIC));
        public static final Item SOLID_FLUID_REACTOR = registerBlock(Blocks.SOLID_FLUID_REACTOR);

        public static final Item GENERATOR = registerBlock(Blocks.GENERATOR, HayoBlockItem::new);
        public static final Item GEOTHERMAL_GENERATOR = registerBlock(Blocks.GEOTHERMAL_GENERATOR);
        public static final Item SOLAR_PANEL = registerBlock(Blocks.SOLAR_PANEL, HayoBlockItem::new);

        public static final Item BATBOX = registerBlock(Blocks.BATBOX);
        public static final Item MFE = registerBlock(Blocks.MFE, new Item.Properties().rarity(Rarity.RARE));
        public static final Item MFSU = registerBlock(Blocks.MFSU, new Item.Properties().rarity(Rarity.RARE));

        public static final Item POWER_CABLE = registerBlock(Blocks.POWER_CABLE, HayoBlockItem::new);
        public static final Item QUANDRUPLE_POWER_CABLE = registerBlock(Blocks.HEAVY_POWER_CABLE, HayoBlockItem::new);
        public static final Item ENERGY_BUS = registerBlock(Blocks.ENERGY_BUS, HayoBlockItem::new);

        public static final Item RUBBER_LOG = registerBlock(Blocks.RUBBER_LOG, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item RESIN_PRODUCING_RUBBER_LOG = registerBlock(Blocks.RESIN_PRODUCING_RUBBER_LOG, props -> props);
        public static final Item RUBBER_WOOD = registerBlock(Blocks.RUBBER_WOOD, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item STRIPPED_RUBBER_LOG = registerBlock(Blocks.STRIPPED_RUBBER_LOG, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item STRIPPED_RUBBER_WOOD = registerBlock(Blocks.STRIPPED_RUBBER_WOOD, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item RUBBER_LEAVES = registerBlock(Blocks.RUBBER_LEAVES);
        public static final Item RUBBER_SAPLING = registerBlock(Blocks.RUBBER_SAPLING);
        public static final Item RUBBER_PLANKS = registerBlock(Blocks.RUBBER_PLANKS, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item RUBBER_STAIRS = registerBlock(Blocks.RUBBER_STAIRS, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item RUBBER_SLAB = registerBlock(Blocks.RUBBER_SLAB, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
        public static final Item RUBBER_DOOR = registerBlock(Blocks.RUBBER_DOOR, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));

        public static final Item MACHINE_BLOCK = registerBlock(Blocks.MACHINE_BLOCK);
        public static final Item ADVANCED_MACHINE_BLOCK = registerBlock(Blocks.ADVANCED_MACHINE_BLOCK);
        public static final Item REFINED_IRON_BLOCK = registerBlock(Blocks.REFINED_IRON_BLOCK);
        public static final Item SILICON_BRONZE_BLOCK = registerBlock(Blocks.SILICON_BRONZE_BLOCK);
        public static final Item RAW_SILICON_BLOCK = registerBlock(Blocks.RAW_SILICON_BLOCK);

        public static final Item CHIPBOARD = registerBlock(Blocks.CHIPBOARD, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
        public static final Item CHIPBOARD_DOOR = registerBlock(Blocks.CHIPBOARD_DOOR, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));

        public static final Item REINFORCED_STONE = registerBlock(Blocks.REINFORCED_STONE);
        public static final Item REINFORCED_GLASS = registerBlock(Blocks.REINFORCED_GLASS);
        public static final Item GLAZED_REINFORCED_STONE = registerBlock(Blocks.GLAZED_REINFORCED_STONE);
        public static final Item REINFORCED_STONE_STAIRS = registerBlock(Blocks.REINFORCED_STONE_STAIRS);
        public static final Item REINFORCED_STONE_SLAB = registerBlock(Blocks.REINFORCED_STONE_SLAB);
        public static final Item REINFORCED_DOOR = registerBlock(Blocks.REINFORCED_DOOR);
        public static final Item REINFORCED_TRAPDOOR = registerBlock(Blocks.REINFORCED_TRAPDOOR);

        public static final Item CHEMFUEL_BUCKET = registerItem("chemfuel_bucket",
                properties -> new BucketItem(Fluids.CHEMFUEL, properties),
                new Item.Properties()
                        .craftRemainder(BUCKET)
                        .stacksTo(1)
                        .component(
                                DataComponents.COOKING_FUEL, new CookingFuel(new ResolvableInt.Constant(2000), ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))
                        )
        );

        private static final TagKey<Item> COPPER_INGOTS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/copper"));
        public static final Item WRENCH = registerItem("wrench", WrenchItem::new, new Item.Properties()
                .stacksTo(1)
                .equippable(EquipmentSlot.MAINHAND)
                .durability(256)
                .enchantable(10)
                .repairable(COPPER_INGOTS)
                .delayedComponent(DataComponents.TOOL, ctx -> new Tool(
                        List.of(
                                Tool.Rule.deniesDrops(ctx.getOrThrow(BlockTags.INCORRECT_FOR_IRON_TOOL)),
                                Tool.Rule.minesAndDrops(ctx.getOrThrow(HBlockTags.WRENCH_MINEABLE), 20F)
                        ), 1F, 1, true)
                ));

        private static final ToolMaterial SILICON_BRONZE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, ToolMaterial.DIAMOND.durability(), 7, 2.0F, 10, ItemTags.SILICON_BRONZE_INGOTS);
        public static final Item SILICON_BRONZE_SWORD = registerItem("silicon_bronze_sword", new Item.Properties().sword(SILICON_BRONZE, 3.0F, -2.4F));
        public static final Item SILICON_BRONZE_SHOVEL = registerItem("silicon_bronze_shovel", new Item.Properties().shovel(SILICON_BRONZE, 1.5F, -3.0F));
        public static final Item SILICON_BRONZE_PICKAXE = registerItem("silicon_bronze_pickaxe", new Item.Properties().pickaxe(SILICON_BRONZE, 1.0F, -2.8F));
        public static final Item SILICON_BRONZE_AXE = registerItem("silicon_bronze_axe", new Item.Properties().axe(SILICON_BRONZE, 6.0F, -3.1F));
        public static final Item SILICON_BRONZE_HOE = registerItem("silicon_bronze_hoe", new Item.Properties().hoe(SILICON_BRONZE, -2.0F, -1.0F));

        private static final ArmorMaterial FLAK_ARMOR = new ArmorMaterial(
                50, ArmorMaterials.makeDefense(3, 6, 8, 3, 11), 10, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC, 2.0F, 0.0F, ItemTags.FLAK_MATERIALS, resourceKey(EquipmentAssets.ROOT_ID, "flak")
        );
        public static final Item FLAK_CHESTPLATE = registerItem("flak_chestplate", Item::new, new Item.Properties().humanoidArmor(FLAK_ARMOR, ArmorType.CHESTPLATE).stacksTo(1));

        private static Item.Properties createBatteryProperties(int capacity, int transferLimit) {
            return new Item.Properties()
                    .stacksTo(1)
                    .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(capacity, transferLimit))
                    .component(EnergyComponents.CHARGES_BLOCKS, Unit.INSTANCE);
        }

        public static final Item BATTERY = registerItem("battery", SimpleElectricItem::new, createBatteryProperties(10_000, 32));
        public static final Item ENERGY_CRYSTAL = registerItem("energy_crystal", SimpleElectricItem::new, createBatteryProperties(100_000, 128));
        public static final Item LAPOTRON_CRYSTAL = registerItem("lapotron_crystal", SimpleElectricItem::new, createBatteryProperties(1_000_000, 512).rarity(Rarity.RARE));

        public static final Item CHAINSAW = registerItem("chainsaw", SimpleElectricItem::new, new Item.Properties()
                .stacksTo(1)
                .equippable(EquipmentSlot.MAINHAND)
                .delayedComponent(DataComponents.TOOL, ctx -> new Tool(
                        List.of(
                                Tool.Rule.deniesDrops(ctx.getOrThrow(BlockTags.INCORRECT_FOR_IRON_TOOL)),
                                Tool.Rule.minesAndDrops(ctx.getOrThrow(HBlockTags.CHAINSAW_MINEABLE), 0.5F)
                        ), 0.5F, 0, false)
                )
                .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(10_000, 32))
                .component(EnergyComponents.ENERGY_TOOL, new EnergyTool(9F, 50, 100))
                .component(EnergyComponents.ATTRIBUTES_WHEN_CHARGED, AttributesWhenCharged.tool(10, -3, 100))
        );

        private static Tool drillTool(HolderLookup.Provider ctx, TagKey<Block> incorrectBlocks) {
            return new Tool(List.of(
                    Tool.Rule.deniesDrops(ctx.getOrThrow(incorrectBlocks)),
                    Tool.Rule.minesAndDrops(ctx.getOrThrow(HBlockTags.DRILL_MINEABLE), 0.5F)
            ), 0.5F, 0, true);
        }

        public static final Item DRILL = registerItem("drill", SimpleElectricItem::new, new Item.Properties()
                .stacksTo(1)
                .equippable(EquipmentSlot.MAINHAND)
                .delayedComponent(DataComponents.TOOL, ctx -> drillTool(ctx, BlockTags.INCORRECT_FOR_IRON_TOOL))
                .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(10_000, 32))
                .component(EnergyComponents.ENERGY_TOOL, new EnergyTool(7F, 50, 100))
                .component(EnergyComponents.ATTRIBUTES_WHEN_CHARGED, AttributesWhenCharged.tool(6, -3, 100)));
        public static final Item DIAMOND_DRILL = registerItem("diamond_drill", SimpleElectricItem::new, new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.RARE)
                .equippable(EquipmentSlot.MAINHAND)
                .delayedComponent(DataComponents.TOOL, ctx -> drillTool(ctx, BlockTags.INCORRECT_FOR_DIAMOND_TOOL))
                .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(10_000, 32))
                .component(EnergyComponents.ENERGY_TOOL, new EnergyTool(9F, 80, 160))
                .component(EnergyComponents.ATTRIBUTES_WHEN_CHARGED, AttributesWhenCharged.tool(8, -3, 160)));

        private static Item.Properties createBatteryPackProperties(int capacity, int transferLimit) {
            return new Item.Properties()
                    .stacksTo(1)
                    .component(DataComponents.EQUIPPABLE,
                            Equippable.builder(ArmorType.CHESTPLATE.getSlot())
                                    .setAsset(resourceKey(EquipmentAssets.ROOT_ID, "battery_pack"))
                                    .build())
                    .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(capacity, transferLimit))
                    .component(EnergyComponents.CHARGES_INVENTORY, Unit.INSTANCE);
        }

        public static final Item BATTERY_PACK = registerItem("battery_pack", SimpleElectricItem::new, createBatteryPackProperties(60_000, 32));
        public static final Item ADVANCED_BATTERY_PACK = registerItem("advanced_battery_pack", SimpleElectricItem::new, createBatteryPackProperties(300_000, 128));

        private static final TagKey<DamageType> BYPASSES_NANO_ARMOR = TagKey.create(Registries.DAMAGE_TYPE, id("bypasses_nano_armor"));
        private static final TagKey<DamageType> BYPASSES_QUANTUM_ARMOR = TagKey.create(Registries.DAMAGE_TYPE, id("bypasses_quantum_armor"));

        private static Item.Properties nanoArmorProperties(ArmorType type, int armor) {
            return new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
                            .setAsset(resourceKey(EquipmentAssets.ROOT_ID, "nano"))
                            .build())
                    .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(100_000, 128))
                    .component(EnergyComponents.ELECTRIC_ARMOR, new ElectricArmor(type.getSlot(), BYPASSES_NANO_ARMOR, armor, 100));
        }

        public static final Item NANO_HELMET = registerItem("nano_helmet", SimpleElectricItem::new, nanoArmorProperties(ArmorType.HELMET, 12));
        public static final Item NANO_CHESTPLATE = registerItem("nano_chestplate", SimpleElectricItem::new, nanoArmorProperties(ArmorType.CHESTPLATE, 36));
        public static final Item NANO_LEGGINGS = registerItem("nano_leggings", SimpleElectricItem::new, nanoArmorProperties(ArmorType.LEGGINGS, 20));
        public static final Item NANO_BOOTS = registerItem("nano_boots", SimpleElectricItem::new, nanoArmorProperties(ArmorType.BOOTS, 12));

        private static Item.Properties quantumArmorProperties(ArmorType type, int damageReduction) {
            return new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .fireResistant()
                    .component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
                            .setAsset(resourceKey(EquipmentAssets.ROOT_ID, "quantum"))
                            .build())
                    .component(EnergyComponents.STORES_ENERGY, new EnergyStorage(1_000_000, 512))
                    .component(EnergyComponents.ELECTRIC_ARMOR, new ElectricArmor(type.getSlot(), BYPASSES_QUANTUM_ARMOR, damageReduction, 200));
        }

        public static final Item QUANTUM_HELMET = registerItem("quantum_helmet", SimpleElectricItem::new, quantumArmorProperties(ArmorType.HELMET, 15));
        public static final Item QUANTUM_CHESTPLATE = registerItem("quantum_chestplate", SimpleElectricItem::new, quantumArmorProperties(ArmorType.CHESTPLATE, 45));
        public static final Item QUANTUM_LEGGINGS = registerItem("quantum_leggings", SimpleElectricItem::new, quantumArmorProperties(ArmorType.LEGGINGS, 25));
        public static final Item QUANTUM_BOOTS = registerItem("quantum_boots", SimpleElectricItem::new, quantumArmorProperties(ArmorType.BOOTS, 15));

        public static final Item WOOD_DUST = registerItem("wood_dust", new Item.Properties()
                .component(DataComponents.COOKING_FUEL, new CookingFuel(
                        new ResolvableInt.Constant(100),
                        ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)
                ))
                .component(DataComponents.COMPOSTABLE, new Compostable(
                        new ResolvableInt.Constant(15)
                ))
        );
        public static final Item STONE_DUST = registerItem("stone_dust");
        public static final Item COAL_DUST = registerItem("coal_dust");
        public static final Item COPPER_DUST = registerItem("copper_dust");
        public static final Item IRON_DUST = registerItem("iron_dust");
        public static final Item GOLD_DUST = registerItem("gold_dust");
        public static final Item DIAMOND_DUST = registerItem("diamond_dust");
        public static final Item ENDER_PEARL_DUST = registerItem("ender_pearl_dust");
        public static final Item NETHERITE_SCRAP_DUST = registerItem("netherite_scrap_dust");
        public static final Item SILICON_DUST = registerItem("silicon_dust");
        public static final Item SILICON_BRONZE_DUST = registerItem("silicon_bronze_dust");

        public static final Item RAW_SILICON = registerItem("raw_silicon");
        public static final Item REFINED_IRON_INGOT = registerItem("refined_iron_ingot");
        public static final Item SILICON_BRONZE_INGOT = registerItem("silicon_bronze_ingot");
        public static final Item REFINED_IRON_NUGGET = registerItem("refined_iron_nugget");
        public static final Item SILICON_BRONZE_NUGGET = registerItem("silicon_bronze_nugget");

        public static final Item STICKY_RESIN = registerItem("sticky_resin");
        public static final Item RUBBER = registerItem("rubber", new Item.Properties()
                .component(
                        DataComponents.COOKING_FUEL,
                        new CookingFuel(new ResolvableInt.Constant(1), ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))
                )
        );
        public static final Item COPPER_WIRE = registerItem("copper_wire");
        public static final Item CIRCUIT = registerItem("circuit");
        public static final Item ADVANCED_CIRCUIT = registerItem("advanced_circuit", new Item.Properties().rarity(Rarity.RARE));
        public static final Item MIXED_METAL_INGOT = registerItem("mixed_metal_ingot");
        public static final Item COMPOSITE_PLATE = registerItem("composite_plate", new Item.Properties().rarity(Rarity.RARE));
        public static final Item CARBON_MESH = registerItem("carbon_mesh");
        public static final Item CARBON_PLATE = registerItem("carbon_plate", new Item.Properties().rarity(Rarity.RARE));

        public static final Item RAW_IRIDIUM_NUGGET = registerItem("raw_iridium_nugget", new Item.Properties().rarity(Rarity.RARE));
        public static final Item RAW_IRIDIUM = registerItem("raw_iridium", new Item.Properties().rarity(Rarity.RARE));
        public static final Item QUANTUM_PLATE = registerItem("quantum_plate", new Item.Properties().rarity(Rarity.UNCOMMON));
        public static final Item COMPRESSED_PLANTS = registerItem("compressed_plants", new Item.Properties()
                .component(DataComponents.COMPOSTABLE, new Compostable(new ResolvableInt.Constant(100)))
        );

        public static final Item CANISTER = registerItem("canister", new Item.Properties().stacksTo(16));
        public static final Item CHEMFUEL_CANISTER = registerItem("chemfuel_canister", new Item.Properties()
                .stacksTo(1)
                .craftRemainder(CANISTER)
                .component(
                        DataComponents.COOKING_FUEL, new CookingFuel(new ResolvableInt.Constant(8000), ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))
                )
        );
        public static final Item NUTRIENT_PASTE = registerItem("nutrient_paste", new Item.Properties().food(new FoodProperties(4, 8F, false)));

        public static final Item OVERCLOCK_UPGRADE = registerItem("overclock_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_a_valid_machine").withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.crafting_speed", "+100%").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.recipe_cost", "+25%").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16));

        public static final Item CAPACITOR_UPGRADE = registerItem("capacitor_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_a_valid_machine").withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.energy_capacity", "+10000").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16));

        public static final Item STREAMLINE_UPGRADE = registerItem("streamline_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_a_valid_machine").withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.heat1").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.heat2").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.crafting_speed", "+300%").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.heat3").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.heat4").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16));

        public static final Item CONFIGURATION_UPGRADE = registerItem("configuration_upgrade",
                SlotConfigurationUpgradeItem::new,
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16));

        public static final Item BLASTING_UPGRADE = registerItem("blasting_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_machine", Component.translatable("block.hayo.electric_furnace")).withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.blasting.desc").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.crafting_speed", "+100%").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16)
        );
        public static final Item SMOKING_UPGRADE = registerItem("smoking_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_machine", Component.translatable("block.hayo.electric_furnace")).withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.smoking.desc").withStyle(ChatFormatting.DARK_AQUA),
                        Component.translatable("hayo.gui.upgrade.crafting_speed", "+100%").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16));

        public static final Item EXOTIC_MATTER_UPGRADE = registerItem("exotic_matter_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_machine", Component.translatable("block.hayo.matter_generator")).withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.exotic_matter.desc").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16)
        );
        public static final Item LIFE_UPGRADE = registerItem("life_upgrade",
                props -> new UpgradeItem(
                        props,
                        Component.translatable("hayo.gui.upgrade.when_in_machine", Component.translatable("block.hayo.matter_generator")).withStyle(ChatFormatting.GRAY),
                        Component.translatable("hayo.gui.upgrade.life.desc").withStyle(ChatFormatting.DARK_AQUA)
                ),
                new Item.Properties().rarity(Rarity.RARE).stacksTo(16)
        );

        public static void initialize() {
        }

        public static Item registerBlock(Block block) {
            return registerBlock(block, BlockItem::new);
        }

        public static <T extends Block> Item registerBlock(T block, BiFunction<T, Item.Properties, Item> constructor) {
            return registerBlock(block, constructor, new Item.Properties());
        }

        public static Item registerBlock(Block block, Item.Properties properties) {
            return registerBlock(block, BlockItem::new, properties);
        }

        public static Item registerBlock(Block block, UnaryOperator<Item.Properties> properties) {
            // why does vanilla Items do it this way now? idk, TODO: migrate other overload to this one
            return registerBlock(block, BlockItem::new, properties.apply(new Item.Properties()));
        }

        public static <T extends Block> Item registerBlock(T block, BiFunction<T, Item.Properties, Item> constructor, Item.Properties properties) {
            @SuppressWarnings("deprecation") var key = ResourceKey.create(Registries.ITEM, block.builtInRegistryHolder().key().identifier());

            return Registry.register(BuiltInRegistries.ITEM, key, constructor.apply(block, properties.setId(key).useBlockDescriptionPrefix().requiredFeatures(block.requiredFeatures())));
        }

        public static Item registerItem(String name) {
            return registerItem(name, Item::new);
        }

        public static Item registerItem(String name, Function<Item.Properties, Item> constructor) {
            return registerItem(name, constructor, new Item.Properties());
        }

        public static Item registerItem(String name, Item.Properties properties) {
            return registerItem(name, Item::new, properties);
        }

        public static Item registerItem(String name, Function<Item.Properties, Item> constructor, Item.Properties properties) {
            var key = resourceKey(Registries.ITEM, name);
            return Registry.register(BuiltInRegistries.ITEM, key, constructor.apply(properties.setId(key)));
        }

        public static void generateDisplayItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
            output.accept(ELECTRIC_FURNACE);
            output.accept(MACERATOR);
            output.accept(COMPRESSOR);
            output.accept(EXTRACTOR);
            output.accept(MATTER_GENERATOR);
            output.accept(SOLID_FLUID_REACTOR);

            output.accept(GENERATOR);
            output.accept(GEOTHERMAL_GENERATOR);
            output.accept(SOLAR_PANEL);

            output.accept(BATBOX);
            output.accept(MFE);
            output.accept(MFSU);

            output.accept(POWER_CABLE);
            output.accept(QUANDRUPLE_POWER_CABLE);
            output.accept(ENERGY_BUS);

            output.accept(RUBBER_LOG);
            output.accept(RESIN_PRODUCING_RUBBER_LOG);
            output.accept(RUBBER_WOOD);
            output.accept(STRIPPED_RUBBER_LOG);
            output.accept(STRIPPED_RUBBER_WOOD);
            output.accept(RUBBER_LEAVES);
            output.accept(RUBBER_SAPLING);
            output.accept(RUBBER_PLANKS);
            output.accept(RUBBER_STAIRS);
            output.accept(RUBBER_SLAB);
            output.accept(RUBBER_DOOR);

            output.accept(MACHINE_BLOCK);
            output.accept(ADVANCED_MACHINE_BLOCK);
            output.accept(REFINED_IRON_BLOCK);
            output.accept(SILICON_BRONZE_BLOCK);
            output.accept(RAW_SILICON_BLOCK);

            output.accept(CHIPBOARD);
            output.accept(CHIPBOARD_DOOR);
            output.accept(REINFORCED_STONE);
            output.accept(REINFORCED_STONE_STAIRS);
            output.accept(REINFORCED_STONE_SLAB);
            output.accept(GLAZED_REINFORCED_STONE);
            output.accept(REINFORCED_GLASS);
            output.accept(REINFORCED_DOOR);
            output.accept(REINFORCED_TRAPDOOR);

            output.accept(CHEMFUEL_BUCKET);

            output.accept(WRENCH);
            output.accept(SILICON_BRONZE_SWORD);
            output.accept(SILICON_BRONZE_SHOVEL);
            output.accept(SILICON_BRONZE_PICKAXE);
            output.accept(SILICON_BRONZE_AXE);
            output.accept(SILICON_BRONZE_HOE);
            output.accept(FLAK_CHESTPLATE);

            output.accept(BATTERY);
            output.accept(EnergyComponents.chargedStack(BATTERY));
            output.accept(ENERGY_CRYSTAL);
            output.accept(EnergyComponents.chargedStack(ENERGY_CRYSTAL));
            output.accept(LAPOTRON_CRYSTAL);
            output.accept(EnergyComponents.chargedStack(LAPOTRON_CRYSTAL));

            output.accept(CHAINSAW, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(CHAINSAW));
            output.accept(DRILL, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(DRILL));
            output.accept(DIAMOND_DRILL, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(DIAMOND_DRILL));

            output.accept(BATTERY_PACK, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(BATTERY_PACK));
            output.accept(ADVANCED_BATTERY_PACK, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(ADVANCED_BATTERY_PACK));

            output.accept(NANO_HELMET, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(NANO_HELMET));
            output.accept(NANO_CHESTPLATE, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(NANO_CHESTPLATE));
            output.accept(NANO_LEGGINGS, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(NANO_LEGGINGS));
            output.accept(NANO_BOOTS, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(NANO_BOOTS));

            output.accept(QUANTUM_HELMET, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(QUANTUM_HELMET));
            output.accept(QUANTUM_CHESTPLATE, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(QUANTUM_CHESTPLATE));
            output.accept(QUANTUM_LEGGINGS, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(QUANTUM_LEGGINGS));
            output.accept(QUANTUM_BOOTS, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            output.accept(EnergyComponents.chargedStack(QUANTUM_BOOTS));

            output.accept(WOOD_DUST);
            output.accept(STONE_DUST);
            output.accept(COAL_DUST);
            output.accept(COPPER_DUST);
            output.accept(IRON_DUST);
            output.accept(GOLD_DUST);
            output.accept(DIAMOND_DUST);
            output.accept(ENDER_PEARL_DUST);
            output.accept(NETHERITE_SCRAP_DUST);
            output.accept(SILICON_DUST);
            output.accept(SILICON_BRONZE_DUST);

            output.accept(RAW_SILICON);
            output.accept(REFINED_IRON_INGOT);
            output.accept(SILICON_BRONZE_INGOT);
            output.accept(REFINED_IRON_NUGGET);
            output.accept(SILICON_BRONZE_NUGGET);

            output.accept(STICKY_RESIN);
            output.accept(RUBBER);
            output.accept(COPPER_WIRE);
            output.accept(CIRCUIT);
            output.accept(ADVANCED_CIRCUIT);
            output.accept(MIXED_METAL_INGOT);
            output.accept(COMPOSITE_PLATE);
            output.accept(CARBON_MESH);
            output.accept(CARBON_PLATE);
            output.accept(RAW_IRIDIUM_NUGGET);
            output.accept(RAW_IRIDIUM);
            output.accept(QUANTUM_PLATE);
            output.accept(COMPRESSED_PLANTS);
            output.accept(CANISTER);
            output.accept(CHEMFUEL_CANISTER);
            output.accept(NUTRIENT_PASTE);

            output.accept(OVERCLOCK_UPGRADE);
            output.accept(CAPACITOR_UPGRADE);
            output.accept(CONFIGURATION_UPGRADE);
            output.accept(STREAMLINE_UPGRADE);
            output.accept(BLASTING_UPGRADE);
            output.accept(SMOKING_UPGRADE);
            output.accept(EXOTIC_MATTER_UPGRADE);
            output.accept(LIFE_UPGRADE);
        }
    }

    public static class ItemTags {
        public static final TagKey<Item> SILICON_BRONZE_INGOTS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/silicon_bronze"));

        public static final TagKey<Item> FLAK_MATERIALS = TagKey.create(Registries.ITEM, id("flak_materials"));
        public static final TagKey<Item> DISABLED_GENERATOR_FUELS = TagKey.create(Registries.ITEM, id("disabled_generator_fuels"));

        public static final TagKey<Item> UPGRADES = TagKey.create(Registries.ITEM, id("upgrades"));
        public static final TagKey<Item> NON_REPEATABLE_UPGRADES = TagKey.create(Registries.ITEM, id("non_repeatable_upgrades"));
        public static final TagKey<Item> MODAL_UPGRADES = TagKey.create(Registries.ITEM, id("modal_upgrades"));
        public static final TagKey<Item> ELECTRIC_FURNACE_UPGRADES = TagKey.create(Registries.ITEM, id("upgrade/electric_furnace"));
        public static final TagKey<Item> MACERATOR_UPGRADES = TagKey.create(Registries.ITEM, id("upgrade/macerator"));
        public static final TagKey<Item> COMPRESSOR_UPGRADES = TagKey.create(Registries.ITEM, id("upgrade/compressor"));
        public static final TagKey<Item> EXTRACTOR_UPGRADES = TagKey.create(Registries.ITEM, id("upgrade/extractor"));
        public static final TagKey<Item> SOLID_FLUID_REACTOR_UPGRADES = TagKey.create(Registries.ITEM, id("upgrade/solid_fluid_reactor"));
        public static final TagKey<Item> MATTER_GENERATOR_UPGRADES = TagKey.create(Registries.ITEM, id("upgrade/matter_generator"));

        public static final TagKey<Item> BATTERY_BOX_BATTERIES = TagKey.create(Registries.ITEM, id("battery_box_batteries"));
    }

    public static class BlockEntityTypes {
        public static final BlockEntityType<GeneratorBlockEntity> GENERATOR = register("generator", GeneratorBlockEntity::new, Blocks.GENERATOR);
        public static final BlockEntityType<GeothermalGeneratorBlockEntity> GEOTHERMAL_GENERATOR = register("geothermal_generator", GeothermalGeneratorBlockEntity::new, Blocks.GEOTHERMAL_GENERATOR);
        public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL = register("solar_panel", SolarPanelBlockEntity::new, Blocks.SOLAR_PANEL);
        public static final BlockEntityType<ElectricFurnaceBlockEntity> ELECTRIC_FURNACE = register("electric_furnace", ElectricFurnaceBlockEntity::new, Blocks.ELECTRIC_FURNACE);
        public static final BlockEntityType<MaceratorBlockEntity> MACERATOR = register("macerator", MaceratorBlockEntity::new, Blocks.MACERATOR);
        public static final BlockEntityType<CompressorBlockEntity> COMPRESSOR = register("compressor", CompressorBlockEntity::new, Blocks.COMPRESSOR);
        public static final BlockEntityType<ExtractorBlockEntity> EXTRACTOR = register("extractor", ExtractorBlockEntity::new, Blocks.EXTRACTOR);
        public static final BlockEntityType<SolidFluidReactorBlockEntity> SOLID_FLUID_REACTOR = register("solid_fluid_reactor", SolidFluidReactorBlockEntity::new, Blocks.SOLID_FLUID_REACTOR);
        public static final BlockEntityType<MatterGeneratorBlockEntity> MATTER_GENERATOR = register("matter_generator", MatterGeneratorBlockEntity::new, Blocks.MATTER_GENERATOR);
        public static final BlockEntityType<BatboxBlockEntity> BATBOX = register("batbox", BatboxBlockEntity::new, Blocks.BATBOX);
        public static final BlockEntityType<MfeBlockEntity> MFE = register("mfe", MfeBlockEntity::new, Blocks.MFE);
        public static final BlockEntityType<MfsuBlockEntity> MFSU = register("mfsu", MfsuBlockEntity::new, Blocks.MFSU);

        public static void initialize() {
        }

        public static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<T> constructor, Block... blocks) {
            var type = FabricBlockEntityTypeBuilder.create(constructor, blocks).build();
            return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name), type);
        }
    }

    public static class Fluids {
        public static final FlowingFluid CHEMFUEL = register("chemfuel", new ChemfuelFluid(
                Fluid.Properties.of()
                        .bucketItem(resourceKey(Registries.ITEM, "chemfuel_bucket"))
                        .soundEvent(net.minecraft.sounds.SoundEvents.BUCKET_FILL)
                        .explosionResistance(100.0F)
                        .drag(0.8F)
                        .fogType(FogType.WATER)
                        .useCameraPositionForFogDetection()
                        .fallDistanceMultiplier(0.0F)
                        .dripstoneTransferProbability(0.17578125)
                        .pathfindable()
        ));

        public static void initialize() {
        }

        public static <T extends Fluid> T register(String name, T fluid) {
            return Registry.register(BuiltInRegistries.FLUID, id(name), fluid);
        }
    }

    public static class MenuTypes {
        public static final MenuType<GeneratorMenu> GENERATOR = register("generator", GeneratorMenu::new);
        public static final MenuType<GeothermalGeneratorMenu> GEOTHERMAL_GENERATOR = register("geothermal_generator", GeothermalGeneratorMenu::new);
        public static final MenuType<ElectricFurnaceMenu> ELECTRIC_FURNACE = register("electric_furnace", ElectricFurnaceMenu::new);
        public static final MenuType<MaceratorMenu> MACERATOR = register("macerator", MaceratorMenu::new);
        public static final MenuType<CompressorMenu> COMPRESSOR = register("compressor", CompressorMenu::new);
        public static final MenuType<ExtractorMenu> EXTRACTOR = register("extractor", ExtractorMenu::new);
        public static final MenuType<SolidFluidReactorMenu> SOLID_FLUID_REACTOR = register("solid_fluid_reactor", SolidFluidReactorMenu::new);
        public static final MenuType<MatterGeneratorMenu> MATTER_GENERATOR = register("matter_generator", MatterGeneratorMenu::new);
        public static final MenuType<EnergyStorageMenu> ENERGY_STORAGE = register("energy_storage", EnergyStorageMenu::new);

        public static void initialize() {
        }

        public static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> constructor) {
            return Registry.register(BuiltInRegistries.MENU, id(name), new MenuType<>(constructor, FeatureFlags.VANILLA_SET));
        }
    }

    public static class FoliagePlacerTypes {
        public static final FoliagePlacerType<RubberFoliagePlacer> RUBBER = register("rubber_foliage_placer", RubberFoliagePlacer.CODEC);

        public static void initialize() {
        }

        public static <T extends FoliagePlacer> FoliagePlacerType<T> register(String name, MapCodec<T> codec) {
            var type = new FoliagePlacerType<>(codec);

            return Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, id(name), type);
        }
    }

    public static class RecipeTypes {
        public static final RecipeType<MaceratingRecipe> MACERATING = register("macerating");
        public static final RecipeType<CompressingRecipe> COMPRESSING = register("compressing");
        public static final RecipeType<ExtractingRecipe> EXTRACTING = register("extracting");
        public static final RecipeType<MatterGeneratingRecipe> MATTER_GENERATING = register("matter_generating");
        public static final RecipeType<FluidDrainingRecipe> FLUID_DRAINING = register("fluid_draining");
        public static final RecipeType<FluidFillingRecipe> FLUID_FILLING = register("fluid_filling");
        public static final RecipeType<SolidFluidReactingRecipe> SOLID_FLUID_REACTING = register("solid_fluid_reacting");

        public static void initialize() {
        }

        private static <T extends Recipe<?>> RecipeType<T> register(String name) {
            var type = new RecipeType<T>() {
                @Override
                public String toString() {
                    return MOD_ID + ":" + name;
                }
            };

            return Registry.register(BuiltInRegistries.RECIPE_TYPE, id(name), type);
        }
    }

    public static class RecipeSerializers {
        public static final RecipeSerializer<MaceratingRecipe> MACERATING = register("macerating", ClassicMachineRecipe.serializer(MaceratingRecipe::new, MaceratingRecipe.DEFAULT_ENERGY));
        public static final RecipeSerializer<CompressingRecipe> COMPRESSING = register("compressing", ClassicMachineRecipe.serializer(CompressingRecipe::new, CompressingRecipe.DEFAULT_ENERGY));
        public static final RecipeSerializer<ExtractingRecipe> EXTRACTING = register("extracting", ClassicMachineRecipe.serializer(ExtractingRecipe::new, ExtractingRecipe.DEFAULT_ENERGY));
        public static final RecipeSerializer<MatterGeneratingRecipe> MATTER_GENERATING = register("matter_generating", new RecipeSerializer<>(MatterGeneratingRecipe.CODEC, MatterGeneratingRecipe.STREAM_CODEC));
        public static final RecipeSerializer<FluidDrainingRecipe> FLUID_DRAINING = register("fluid_draining", new RecipeSerializer<>(FluidDrainingRecipe.CODEC, FluidDrainingRecipe.STREAM_CODEC));
        public static final RecipeSerializer<FluidFillingRecipe> FLUID_FILLING = register("fluid_filling", new RecipeSerializer<>(FluidFillingRecipe.CODEC, FluidFillingRecipe.STREAM_CODEC));
        public static final RecipeSerializer<SolidFluidReactingRecipe> SOLID_FLUID_REACTING = register("solid_fluid_reacting", new RecipeSerializer<>(SolidFluidReactingRecipe.CODEC, SolidFluidReactingRecipe.STREAM_CODEC));

        public static void initialize() {
            RecipeSynchronization.synchronizeRecipeSerializer(MACERATING);
            RecipeSynchronization.synchronizeRecipeSerializer(COMPRESSING);
            RecipeSynchronization.synchronizeRecipeSerializer(EXTRACTING);
            RecipeSynchronization.synchronizeRecipeSerializer(MATTER_GENERATING);
            RecipeSynchronization.synchronizeRecipeSerializer(FLUID_DRAINING);
            RecipeSynchronization.synchronizeRecipeSerializer(FLUID_FILLING);
            RecipeSynchronization.synchronizeRecipeSerializer(SOLID_FLUID_REACTING);
        }

        private static <T extends Recipe<?>> RecipeSerializer<T> register(String name, RecipeSerializer<T> serializer) {
            return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id(name), serializer);
        }
    }

    public static class StructureTypes {
        public static final StructureType<NetherStationStructure> NETHER_STATION = register("nether_station", NetherStationStructure.CODEC);

        public static void initialize() {
        }

        private static <S extends Structure> StructureType<S> register(String name, MapCodec<S> codec) {
            return Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id(name), () -> codec);
        }
    }

    public static class StructurePieceTypes {
        public static final StructurePieceType NETHER_STATION = register("nether_station", NetherStationPiece::new);

        public static void initialize() {
        }

        private static StructurePieceType register(String name, StructurePieceType.ContextlessType type) {
            return register(name, (StructurePieceType) type);
        }

        private static StructurePieceType register(String name, StructurePieceType type) {
            return Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id(name), type);
        }
    }

    public static final class SoundEvents {
        public static final SoundEvent STICKY_RESIN_COLLECT = register("sticky_resin_collect");
        public static final SoundEvent WRENCH_USE = register("wrench_use");

        public static void initialize() {
        }

        private static SoundEvent register(String name) {
            return Registry.register(BuiltInRegistries.SOUND_EVENT, id(name), SoundEvent.createVariableRangeEvent(id(name)));
        }
    }

    public static class PacketPayloads {
        public static final CustomPacketPayload.Type<HayoConfig.ClientboundPayload> CONFIG = registerClientbound("config", HayoConfig.ClientboundPayload.STREAM_CODEC);

        public static void initialize() {
        }

        private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> registerServerbound(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            var type = new CustomPacketPayload.Type<T>(id(name));
            PayloadTypeRegistry.serverboundPlay().register(type, codec);
            return type;
        }

        private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> registerClientbound(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            var type = new CustomPacketPayload.Type<T>(id(name));
            PayloadTypeRegistry.clientboundPlay().register(type, codec);
            return type;
        }
    }
}