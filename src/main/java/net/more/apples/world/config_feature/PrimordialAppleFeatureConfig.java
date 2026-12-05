package net.more.apples.world.config_feature;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WaterloggedVegetationPatchFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.more.apples.MoreThanApples;

/** Small puddles in the Primordial Apple Biome. */
public class PrimordialAppleFeatureConfig {
    public static final ResourceKey<Feature> MUD_PUDDLE_KEY = ResourceKey.create(Registries.FEATURE,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mud_puddle"));

    @SuppressWarnings("deprecation")
    public static void bootstrap(BootstrapContext<Feature> context) {
        // Like the clay pools of lush caves: water only goes where the sides and bottom hold it in.
        context.register(MUD_PUDDLE_KEY, new WaterloggedVegetationPatchFeature(
                HolderSet.direct(Block::builtInRegistryHolder, Blocks.MUD, Blocks.GRASS_BLOCK, Blocks.DIRT),
                BlockStateProvider.holderOf(Blocks.MUD),
                context.lookup(Registries.PLACED_FEATURE).getOrThrow(VegetationPlacements.PATCH_WATERLILY), // unused: chance 0
                CaveSurface.FLOOR,
                ConstantInt.of(1),          // depth of the ground layer
                0.0F,
                5,                          // how far up or down it looks for the ground
                0.0F,                       // vegetation chance
                UniformInt.of(1, 3),        // puddle radius
                0.5F));                     // ragged edges
    }
}
