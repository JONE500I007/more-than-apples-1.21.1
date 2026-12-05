package net.more.apples.world.biome.biomes_regions.primordial_apple_biome;

import net.more.apples.world.placed_feature.PrimordialApplePlacedFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.more.apples.MoreThanApples;

/**
 * Primordial Apple Biome: a copy of vanilla's Mangrove Swamp (OverworldBiomes.mangroveSwamp), without the mangrove
 * trees. Its mud ground is in ModPrimordialAppleMaterialRules; the giant tree is a structure.
 */
public class PrimordialAppleBiome {
    public static final ResourceKey<Biome> PRIMORDIAL_APPLE_BIOME = ResourceKey.create(Registries.BIOME,
            Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_biome"));

    public static void boostrap(BootstrapContext<Biome> context) {
        context.register(PRIMORDIAL_APPLE_BIOME, create(context));
    }

    private static Biome create(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder mobs = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.swampSpawns(mobs, 70);
        mobs.addSpawn(EntityTypes.TROPICAL_FISH, 25, 8, 8);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));
        BiomeDefaultFeatures.addFossilDecoration(generation);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        generation.addFeature(GenerationStep.Decoration.LAKES, PrimordialApplePlacedFeature.MUD_PUDDLE_PLACED_KEY);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addMangroveSwampDisks(generation);
        // vanilla's addMangroveSwampVegetation, without TREES_MANGROVE
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_WATERLILY);
        BiomeDefaultFeatures.addMangroveSwampExtraVegetation(generation);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.9F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(0x78A7FF))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(-4138753))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.vector3fFromRGB24(-11699616))
                .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SWAMP))
                .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(3832426)
                        .foliageColorOverride(9285927)
                        .dryFoliageColorOverride(8082228)
                        .grassColorModifier(BiomeSpecialEffects.GrassColorModifier.SWAMP)
                        .build())
                .mobSpawnSettings(mobs.build())
                .generationSettings(generation.build())
                .build();
    }
}
