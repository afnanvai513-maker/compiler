package tidal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public class TidalOcean implements ModInitializer {
    private static final List<Item> ITEMS = new ArrayList<>();

    static Block log, leaves, coconut;

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("tidal", path);
    }

    private static Block add(String name, Block copy, Function<BlockBehaviour.Properties, Block> factory,
                             int burn, int spread) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                factory.apply(BlockBehaviour.Properties.ofFullCopy(copy).setId(blockKey)));

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        Item.Properties props = new Item.Properties().setId(itemKey).useBlockDescriptionPrefix();
        Item item;
        if (block instanceof CoconutBlock) {
            item = new CoconutItem(block, props.food(new FoodProperties.Builder()
                    .nutrition(4).saturationModifier(0.3F).build()));
        } else {
            item = block instanceof DoorBlock ? new DoubleHighBlockItem(block, props) : new BlockItem(block, props);
        }
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));

        FlammableBlockRegistry.getDefaultInstance().add(block, burn, spread);
        return block;
    }

    @Override
    public void onInitialize() {
        BlockSetType set = BlockSetTypeBuilder.copyOf(BlockSetType.OAK).register(id("tidewood"));
        WoodType wood = WoodTypeBuilder.copyOf(WoodType.OAK).register(id("tidewood"), set);

        log = add("tidewood_log", Blocks.OAK_LOG, RotatedPillarBlock::new, 5, 5);
        Block bark = add("tidewood_wood", Blocks.OAK_WOOD, RotatedPillarBlock::new, 5, 5);
        Block sLog = add("stripped_tidewood_log", Blocks.STRIPPED_OAK_LOG, RotatedPillarBlock::new, 5, 5);
        Block sBark = add("stripped_tidewood_wood", Blocks.STRIPPED_OAK_WOOD, RotatedPillarBlock::new, 5, 5);
        Block planks = add("tidewood_planks", Blocks.OAK_PLANKS, Block::new, 5, 20);
        add("tidewood_stairs", Blocks.OAK_STAIRS, p -> new StairBlock(planks.defaultBlockState(), p), 5, 20);
        add("tidewood_slab", Blocks.OAK_SLAB, SlabBlock::new, 5, 20);
        add("tidewood_fence", Blocks.OAK_FENCE, FenceBlock::new, 5, 20);
        add("tidewood_fence_gate", Blocks.OAK_FENCE_GATE, p -> new FenceGateBlock(wood, p), 5, 20);
        add("tidewood_door", Blocks.OAK_DOOR, p -> new DoorBlock(set, p), 0, 0);
        add("tidewood_trapdoor", Blocks.OAK_TRAPDOOR, p -> new TrapDoorBlock(set, p), 0, 0);
        add("tidewood_button", Blocks.OAK_BUTTON, p -> new ButtonBlock(set, 30, p), 0, 0);
        add("tidewood_pressure_plate", Blocks.OAK_PRESSURE_PLATE, p -> new PressurePlateBlock(set, p), 0, 0);
        leaves = add("tidewood_leaves", Blocks.OAK_LEAVES, p -> new TintedParticleLeavesBlock(0.01F, p), 30, 60);

        add("tidewood_sapling", Blocks.OAK_SAPLING, PalmSaplingBlock::new, 0, 0);
        coconut = add("coconut", Blocks.OAK_PLANKS, p -> new CoconutBlock(p.noOcclusion()), 0, 0);

        Registry.register(BuiltInRegistries.FEATURE_TYPE, id("palm"), PalmFeature.CODEC);
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(ResourceKey.create(Registries.BIOME, id("open_sea"))),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                ResourceKey.create(Registries.PLACED_FEATURE, id("palm")));

        BlockTransformerHelper.registerStripping(log, sLog);
        BlockTransformerHelper.registerStripping(bark, sBark);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("tidal"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tidal"))
                .icon(() -> new ItemStack(ITEMS.get(0)))
                .displayItems((params, output) -> ITEMS.forEach(output::accept))
                .build());
    }
}
