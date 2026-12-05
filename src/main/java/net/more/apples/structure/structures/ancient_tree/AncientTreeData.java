package net.more.apples.structure.structures.ancient_tree;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.more.apples.MoreThanApples;

/** The Ancient Apple Tree: its keys, biomes and how often it appears. */
public class AncientTreeData {
    public static final ResourceKey<Structure> ANCIENT_APPLE_TREE = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "ancient_apple_tree"));
    public static final ResourceKey<StructureSet> ANCIENT_APPLE_TREE_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "ancient_apple_tree"));

    public static void bootstrapStructure(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        // Placed after the normal trees and plants, so its leaves are not overwritten by them.
        context.register(ANCIENT_APPLE_TREE, new AncientTreeStructure(
                new Structure.StructureSettings.Builder(
                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
                                        "has_structure/ancient_apple_tree")))
                )
                        .generationStep(GenerationStep.Decoration.TOP_LAYER_MODIFICATION)
                        .terrainAdapation(TerrainAdjustment.NONE)
                        .build()));
    }

    public static void bootstrapSet(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        // about one per 4x4 chunks, at least 2 chunks apart. (As a feature it was one per 12 chunks.)
        context.register(ANCIENT_APPLE_TREE_SET, new StructureSet(
                structures.getOrThrow(ANCIENT_APPLE_TREE),
                new RandomSpreadStructurePlacement(4, 2, RandomSpreadType.LINEAR, 20261205)
        ));
    }
}
