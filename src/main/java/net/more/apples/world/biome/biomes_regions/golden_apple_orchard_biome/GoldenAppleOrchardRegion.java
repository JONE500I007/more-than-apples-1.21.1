package net.more.apples.world.biome.biomes_regions.golden_apple_orchard_biome;

import net.biome.api.climate.ClimatePoints;
import net.biome.api.climate.Continentalness;
import net.biome.api.climate.Erosion;
import net.biome.api.climate.Humidity;
import net.biome.api.climate.Temperature;
import net.biome.api.climate.Weirdness;
import net.biome.api.region.BiomeRegion;
import net.minecraft.resources.Identifier;
import net.more.apples.MoreThanApples;

import static net.more.apples.world.biome.biomes_regions.golden_apple_orchard_biome.GoldenAppleOrchardBiome.GOLDEN_APPLE_ORCHARD;

/** Where GoldenAppleOrchardBiome generates in the Overworld (see ModBiomeRegions for what the values mean). */
public final class GoldenAppleOrchardRegion {
	private GoldenAppleOrchardRegion() {
	}

	public static void register() {
		BiomeRegion.builder(Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "golden_apple_orchard_region"))
				.overworld()
				.weight(4)
				.addBiome(ClimatePoints.builder()
						.temperature(Temperature.between(Temperature.NEUTRAL, Temperature.WARM))
						.humidity(Humidity.between(Humidity.NEUTRAL, Humidity.WET))
						.continentalness(Continentalness.MID_INLAND, Continentalness.INLAND)
						.erosion(Erosion.EROSION_5, Erosion.EROSION_6)
						.depth(-1.0F, 1.0F)
						.weirdness(Weirdness.MID_SLICE_NORMAL_DESCENDING, Weirdness.LOW_SLICE_NORMAL_DESCENDING)
						.overlay(), GOLDEN_APPLE_ORCHARD)
				.register();
	}
}
