package net.more.apples.structure.structures.badlands_hideout;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.more.apples.MoreThanApples;

/** The hideout in the badlands (a single jigsaw piece). */
public class BadlandsHideoutData {
    public static final ResourceKey<Structure> BADLANDS_HIDEOUT = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "badlands_hideout"));
    public static final ResourceKey<StructureSet> BADLANDS_HIDEOUT_SET = ResourceKey.create(
            Registries.STRUCTURE_SET,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "badlands_hideout"));

    public static void bootstrapStructure(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<StructureTemplatePool> pools = context.lookup(Registries.TEMPLATE_POOL);

        context.register(BADLANDS_HIDEOUT, new JigsawStructure(
                new Structure.StructureSettings.Builder(
                        biomes.getOrThrow(TagKey.create(Registries.BIOME,
                                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
                                        "has_structure/badlands_hideout")))
                )
                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
                        .build(),
                pools.getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
                        Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID,
                                "badlands_hideout"))),
                1,                                          // maxDepth (single piece, no jigsaw expansion)
                ConstantHeight.of(VerticalAnchor.absolute(1)), // startHeight
                false,                                      // useExpansionHack
                Heightmap.Types.WORLD_SURFACE_WG            // projectStartToHeightmap
        ));
    }

    public static void bootstrapSet(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        context.register(BADLANDS_HIDEOUT_SET, new StructureSet(
                structures.getOrThrow(BADLANDS_HIDEOUT),
                new RandomSpreadStructurePlacement(32, 8, RandomSpreadType.LINEAR, 1122)
        ));
    }
}
