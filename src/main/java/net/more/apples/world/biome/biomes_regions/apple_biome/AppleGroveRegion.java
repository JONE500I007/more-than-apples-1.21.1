package net.more.apples.world.biome.biomes_regions.apple_biome;

import net.biome.api.climate.ClimatePoints;
import net.biome.api.climate.Continentalness;
import net.biome.api.climate.Erosion;
import net.biome.api.climate.Humidity;
import net.biome.api.climate.Temperature;
import net.biome.api.climate.Weirdness;
import net.biome.api.region.BiomeRegion;
import net.minecraft.resources.Identifier;
import net.more.apples.MoreThanApples;

import static net.more.apples.world.biome.biomes_regions.apple_biome.AppleGroveBiome.APPLE_GROVE;

/** Where AppleGroveBiome generates in the Overworld (see ModBiomeRegions for what the values mean). */
public final class AppleGroveRegion {
	private AppleGroveRegion() {
	}

	public static void register() {
		BiomeRegion.builder(Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "apple_grove_region"))
				.overworld()
				.weight(6)
				.addBiome(ClimatePoints.builder()
						.temperature(Temperature.between(Temperature.NEUTRAL, Temperature.WARM))
						.humidity(Humidity.between(Humidity.NEUTRAL, Humidity.WET))
						.continentalness(Continentalness.MID_INLAND, Continentalness.INLAND)
						.erosion(Erosion.EROSION_5, Erosion.EROSION_6)
						.depth(-1.0F, 1.0F)
						.weirdness(Weirdness.MID_SLICE_NORMAL_DESCENDING, Weirdness.LOW_SLICE_NORMAL_DESCENDING)
						.overlay(), APPLE_GROVE)
				.register();
	}
}
