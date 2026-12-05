package net.more.apples.structure.structures.hollow_veil_apple_tree;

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

/** The Hollow Veil Apple Tree: its keys, biomes and how often it appears. */
public class HollowVeilAppleTreeData {
    public static final ResourceKey<Structure> HOLLOW_VEIL_APPLE_TREE = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "hollow_veil_apple_tree"));
    public static final ResourceKey<StructureSet> HOLLOW_VEIL_APPLE_TREE_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "hollow_veil_apple_tree"));

    public static void bootstrapStructure(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        // The Hollow Veil Apple Tree: a hollow woven tree. Placed after the normal trees and plants
        // (TOP_LAYER_MODIFICATION), so its leaves are not overwritten by them.
        context.register(HOLLOW_VEIL_APPLE_TREE, new HollowVeilAppleTreeStructure(
                new Structure.StructureSettings.Builder(
                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
                                        "has_structure/hollow_veil_apple_tree")))
                )
                        .generationStep(GenerationStep.Decoration.TOP_LAYER_MODIFICATION)
                        .terrainAdapation(TerrainAdjustment.NONE)
                        .build()));
    }

    public static void bootstrapSet(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        // about one per 7x7 chunks, at least 5 chunks (80 blocks) apart, only where its biomes are.
        // Closest to the apple tree rarity that still leaves room for a tree about 70 blocks wide.
        context.register(HOLLOW_VEIL_APPLE_TREE_SET, new StructureSet(
                structures.getOrThrow(HOLLOW_VEIL_APPLE_TREE),
                new RandomSpreadStructurePlacement(7, 5, RandomSpreadType.LINEAR, 20261206)
        ));
    }
}
