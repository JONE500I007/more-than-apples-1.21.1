package net.more.apples.structure.structures.just_test;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.more.apples.MoreThanApples;

/** The just_test structure (disabled). */
public class JustTestData {
    public static final ResourceKey<Structure> JUST_TEST = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "just_test"));
    public static final ResourceKey<StructureSet> JUST_TEST_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "just_test"));

    // Not registered at the moment. To use it again, uncomment and call it from ModStructures / ModStructureSets.

    // Structure
//        context.register(JUST_TEST, new JigsawStructure(
//                new Structure.StructureSettings.Builder(
//                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
//                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                        "has_structure/just_test")))
//                )
//                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
//                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
//                        .build(),
//                pools.getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
//                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                "just_test/start_pool"))),
//                1,                                          // maxDepth
//                ConstantHeight.of(VerticalAnchor.absolute(1)), // startHeight
//                false,                                      // useExpansionHack
//                Heightmap.Types.WORLD_SURFACE_WG            // projectStartToHeightmap
//        ));

    // Structure set
//        context.register(JUST_TEST, new StructureSet(
//                structures.getOrThrow(JUST_TEST),
//                new RandomSpreadStructurePlacement(32, 8, RandomSpreadType.LINEAR, 12345)
//        ));
}
