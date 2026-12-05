package net.more.apples.structure.structures.tower_room;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.more.apples.MoreThanApples;

/** The tower_room structure (disabled). */
public class TowerRoomData {
    public static final ResourceKey<Structure> TOWER_ROOM = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "tower_room"));
    public static final ResourceKey<StructureSet> TOWER_ROOM_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "tower_room"));

    // Not registered at the moment. To use it again, uncomment and call it from ModStructures / ModStructureSets.

    // Structure
//        context.register(TOWER_ROOM, new JigsawStructure(
//                new Structure.StructureSettings.Builder(
//                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
//                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                        "has_structure/tower_room")))
//                )
//                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
//                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
//                        .build(),
//                pools.getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
//                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                "tower_room/start_pool"))),
//                2,                                          // maxDepth
//                ConstantHeight.of(VerticalAnchor.absolute(1)), // startHeight
//                false,                                      // useExpansionHack
//                Heightmap.Types.WORLD_SURFACE_WG            // projectStartToHeightmap
//        ));
//        context.register(TOWER_ROOM, new ModFixedStructure(
//                new Structure.StructureSettings.Builder(
//                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
//                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                        "has_structure/tower_room")))
//                )
//                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
//                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
//                        .build(),
//                ResourceKey.create(Registries.TEMPLATE_POOL,
//                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "tower_room/start_pool")),
//                2,
//                Rotation.NONE
//        ));

    // Structure set
//        context.register(TOWER_ROOM, new StructureSet(
//                structures.getOrThrow(TOWER_ROOM),
//                new RandomSpreadStructurePlacement(4, 2, RandomSpreadType.LINEAR, 445566)
//        ));
}
