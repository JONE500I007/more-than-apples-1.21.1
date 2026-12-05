package net.more.apples.structure.structures.dng_room;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.more.apples.MoreThanApples;

/** The dng_room structure (disabled). */
public class DngRoomData {
    public static final ResourceKey<Structure> DNG_ROOM = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "dng_room"));
    public static final ResourceKey<StructureSet> DNG_ROOM_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "dng_room"));

    // Not registered at the moment. To use it again, uncomment and call it from ModStructures / ModStructureSets.

    // Structure
//        context.register(DNG_ROOM, new JigsawStructure(
//                new Structure.StructureSettings.Builder(
//                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
//                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                        "has_structure/dng_room")))
//                )
//                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
//                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
//                        .build(),
//                pools.getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
//                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                "dng_room/start_pool"))),
//                4,                                          // maxDepth
//                ConstantHeight.of(VerticalAnchor.absolute(1)), // startHeight
//                false,                                      // useExpansionHack
//                Heightmap.Types.WORLD_SURFACE_WG            // projectStartToHeightmap
//        ));
//        context.register(DNG_ROOM, new ModFixedStructure(
//                new Structure.StructureSettings.Builder(
//                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
//                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
//                                        "has_structure/dng_room")))
//                )
//                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
//                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
//                        .build(),
//                ResourceKey.create(Registries.TEMPLATE_POOL,
//                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "dng_room/start_pool")),
//                4,
//                Rotation.NONE
//        ));

    // Structure set
//        context.register(DNG_ROOM, new StructureSet(
//                structures.getOrThrow(DNG_ROOM),
//                new RandomSpreadStructurePlacement(4, 2, RandomSpreadType.LINEAR, 12345)
//        ));
}
