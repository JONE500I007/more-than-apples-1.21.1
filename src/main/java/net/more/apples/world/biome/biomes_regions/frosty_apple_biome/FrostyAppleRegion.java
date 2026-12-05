package net.more.apples.world.biome.biomes_regions.frosty_apple_biome;

import net.biome.api.climate.ClimatePoints;
import net.biome.api.climate.Continentalness;
import net.biome.api.climate.Erosion;
import net.biome.api.climate.Humidity;
import net.biome.api.climate.Weirdness;
import net.biome.api.region.BiomeRegion;
import net.minecraft.resources.Identifier;
import net.more.apples.MoreThanApples;

import static net.more.apples.world.biome.biomes_regions.frosty_apple_biome.FrostyAppleBiome.FROSTY_APPLE;

/** Where FrostyAppleBiome generates in the Overworld (see ModBiomeRegions for what the values mean). */
public final class FrostyAppleRegion {
	private FrostyAppleRegion() {
	}

	public static void register() {
		// Temperature exactly -0.45 (the border between frozen and cold), the same as before with TerraBlender:
		// TerraBlender's span(COOL, FROZEN) takes the start of COOL (-0.45) and the end of FROZEN (-0.45).
		// For the whole range from frozen to cold use Temperature.between(Temperature.FROZEN, Temperature.COLD).
		BiomeRegion.builder(Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "frosty_apple_region"))
				.overworld()
				.weight(5)
				.addBiome(ClimatePoints.builder()
						.temperature(-0.45F, -0.45F)
						.humidity(Humidity.between(Humidity.ARID, Humidity.NEUTRAL))
						.continentalness(Continentalness.NEAR_INLAND, Continentalness.FAR_INLAND)
						.erosion(Erosion.EROSION_5, Erosion.EROSION_6)
						.depth(-1.0F, 1.0F)
						.weirdness(Weirdness.MID_SLICE_NORMAL_ASCENDING, Weirdness.MID_SLICE_NORMAL_DESCENDING, Weirdness.VALLEY)
						.overlay(), FROSTY_APPLE)
				.register();
	}
}
