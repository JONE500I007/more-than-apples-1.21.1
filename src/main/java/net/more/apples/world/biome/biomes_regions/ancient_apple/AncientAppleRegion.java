package net.more.apples.world.biome.biomes_regions.ancient_apple;

import net.biome.api.climate.ClimatePoints;
import net.biome.api.climate.Continentalness;
import net.biome.api.climate.Humidity;
import net.biome.api.climate.Temperature;
import net.biome.api.climate.Weirdness;
import net.biome.api.region.BiomeRegion;
import net.minecraft.resources.Identifier;
import net.more.apples.MoreThanApples;

import static net.more.apples.world.biome.biomes_regions.ancient_apple.AncientAppleBiome.ANCIENT_APPLE_WILDS;

/** Where AncientAppleBiome generates in the Overworld (see ModBiomeRegions for what the values mean). */
public final class AncientAppleRegion {
	private AncientAppleRegion() {
	}

	public static void register() {
		BiomeRegion.builder(Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "ancient_apple_wilds"))
				.overworld()
				.weight(5)
				.addBiome(ClimatePoints.builder()
						.temperature(Temperature.between(Temperature.COLD, Temperature.NEUTRAL))
						.humidity(Humidity.between(Humidity.DRY, Humidity.NEUTRAL))
						.continentalness(Continentalness.MID_INLAND, Continentalness.INLAND)
						.erosion(0.05F, 1.0F)
						.depth(-1.0F, 1.0F)
						.weirdness(Weirdness.PEAK_VARIANT, Weirdness.HIGH_SLICE_VARIANT_DESCENDING)
						.overlay(), ANCIENT_APPLE_WILDS)
				.register();
	}
}
