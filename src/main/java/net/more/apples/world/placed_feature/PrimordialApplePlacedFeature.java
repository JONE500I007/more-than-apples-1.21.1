package net.more.apples.world.placed_feature;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.more.apples.MoreThanApples;
import net.more.apples.world.config_feature.PrimordialAppleFeatureConfig;

public class PrimordialApplePlacedFeature {
    public static final ResourceKey<PlacedFeature> MUD_PUDDLE_PLACED_KEY = ResourceKey.create(Registries.PLACED_FEATURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mud_puddle_placed"));

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        context.register(MUD_PUDDLE_PLACED_KEY, new PlacedFeature(
                context.lookup(Registries.FEATURE).getOrThrow(PrimordialAppleFeatureConfig.MUD_PUDDLE_KEY),
                List.of(CountPlacement.of(4),          // tries per chunk: more = more puddles
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome())));
    }
}
