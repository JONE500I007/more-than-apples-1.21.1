package net.more.apples.structure.structures.mother_apple_tree;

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

/** The Mother Apple Tree: its keys, biomes and how often it appears. */
public class MotherAppleTreeData {
    public static final ResourceKey<Structure> MOTHER_APPLE_TREE = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mother_apple_tree"));
    public static final ResourceKey<StructureSet> MOTHER_APPLE_TREE_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mother_apple_tree"));

    public static void bootstrapStructure(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        // The Mother Apple Tree. Placed after the normal trees and plants, so they do not overwrite it.
        context.register(MOTHER_APPLE_TREE, new MotherAppleTreeStructure(
                new Structure.StructureSettings.Builder(
                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
                                        "has_structure/mother_apple_tree")))
                )
                        .generationStep(GenerationStep.Decoration.TOP_LAYER_MODIFICATION)
                        .terrainAdapation(TerrainAdjustment.NONE)
                        .build()));
    }

    public static void bootstrapSet(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        // spacing, separation (in chunks). Only matters once the tag has_structure/mother_apple_tree has a biome.
        // Note: world generation would cut the tree off about 128 blocks from the middle (see MotherAppleTreeShape.MAX_REACH).
        context.register(MOTHER_APPLE_TREE_SET, new StructureSet(
                structures.getOrThrow(MOTHER_APPLE_TREE),
                new RandomSpreadStructurePlacement(48, 32, RandomSpreadType.LINEAR, 20261206)
        ));
    }
}
