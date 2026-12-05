package net.more.apples.structure.structures.test_dungeon;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.more.apples.MoreThanApples;

/** The test_dungeon structure (disabled). */
public class TestDungeonData {
    public static final ResourceKey<Structure> TEST_DUNGEON = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "test_dungeon"));
    public static final ResourceKey<StructureSet> TEST_DUNGEON_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "test_dungeon"));

    // Not registered at the moment. To use it again, uncomment and call it from ModStructures / ModStructureSets.

    // Structure
//        context.register(TEST_DUNGEON, new JigsawStructure(
//                new Structure.StructureSettings.Builder(
//                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
//                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                        "has_structure/test_dungeon")))
//                )
//                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
//                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
//                        .build(),
//                pools.getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
//                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                "test_dungeon/start"))),
//                3,
//                ConstantHeight.of(VerticalAnchor.absolute(1)),
//                false,
//                Heightmap.Types.WORLD_SURFACE_WG
//        ));

    // Structure set
//        context.register(TEST_DUNGEON, new StructureSet(
//                structures.getOrThrow(TEST_DUNGEON),
//                new RandomSpreadStructurePlacement(32, 8, RandomSpreadType.LINEAR, 224455)
//        ));
}
