package net.more.apples.structure.structures.primordial_apple_tree;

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

/** The Primordial Apple Tree: its keys, biomes and how often it appears. */
public class PrimordialAppleTreeData {
    public static final ResourceKey<Structure> PRIMORDIAL_APPLE_TREE = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_tree"));
    public static final ResourceKey<StructureSet> PRIMORDIAL_APPLE_TREE_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_tree"));

    public static void bootstrapStructure(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        // The Primordial Apple Tree: a giant tree. Placed after the normal trees and plants
        // (TOP_LAYER_MODIFICATION), so its leaves are not overwritten by them.
        context.register(PRIMORDIAL_APPLE_TREE, new PrimordialAppleTreeStructure(
                new Structure.StructureSettings.Builder(
                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
                                        "has_structure/primordial_apple_tree")))
                )
                        .generationStep(GenerationStep.Decoration.TOP_LAYER_MODIFICATION)
                        .terrainAdapation(TerrainAdjustment.NONE)
                        .build()));
    }

    public static void bootstrapSet(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        // about one per 5x5 chunks, at least 3 chunks (48 blocks) apart, only where its biomes are.
        // Closest to the apple tree rarity that still leaves room for a tree about 50 blocks wide.
        context.register(PRIMORDIAL_APPLE_TREE_SET, new StructureSet(
                structures.getOrThrow(PRIMORDIAL_APPLE_TREE),
                new RandomSpreadStructurePlacement(5, 3, RandomSpreadType.LINEAR, 20261204)
        ));
    }
}
