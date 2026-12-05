package net.more.apples.world.biome.biomes_regions.primordial_apple_biome;

import net.biome.api.climate.ClimatePoints;
import net.biome.api.climate.Continentalness;
import net.biome.api.climate.Erosion;
import net.biome.api.climate.Temperature;
import net.biome.api.region.BiomeRegion;
import net.minecraft.resources.Identifier;
import net.more.apples.MoreThanApples;

import static net.more.apples.world.biome.biomes_regions.primordial_apple_biome.PrimordialAppleBiome.PRIMORDIAL_APPLE_BIOME;

/** Where PrimordialAppleBiome generates in the Overworld (see ModBiomeRegions for what the values mean). */
public final class PrimordialAppleRegion {
	private PrimordialAppleRegion() {
	}

	public static void register() {
		// Primordial Apple Biome: warm, flat, low land like the Mangrove Swamp, with wider ranges so it is big.
		// weight = how common (vanilla = 10). Wider ranges = bigger pieces.
		BiomeRegion.builder(Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_region"))
				.overworld()
				.weight(5)
				.addBiome(ClimatePoints.builder()
						.temperature(Temperature.between(Temperature.NEUTRAL, Temperature.HOT))
						.continentalness(Continentalness.COAST, Continentalness.NEAR_INLAND, Continentalness.MID_INLAND,
								Continentalness.FAR_INLAND)
						.erosion(Erosion.EROSION_4, Erosion.EROSION_5, Erosion.EROSION_6)
						.depth(-1.0F, 1.0F)
						.overlay(), PRIMORDIAL_APPLE_BIOME)
				.register();
	}
}
