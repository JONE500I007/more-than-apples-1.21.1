package net.more.apples.world.biome;

import net.more.apples.world.biome.biomes_regions.ancient_apple.AncientAppleRegion;
import net.more.apples.world.biome.biomes_regions.apple_biome.AppleGroveRegion;
import net.more.apples.world.biome.biomes_regions.frosty_apple_biome.FrostyAppleRegion;
import net.more.apples.world.biome.biomes_regions.golden_apple_orchard_biome.GoldenAppleOrchardRegion;
import net.more.apples.world.biome.biomes_regions.primordial_apple_biome.PrimordialAppleRegion;

/**
 * Places the More Than Apples biomes in the Overworld with JONE500 Biome API (this used to be TerraBlender).
 *
 * <p>Each biome has a region of its own, with the same ids and weights as before. Vanilla patches have weight 10.
 * Inside its region's patches a biome appears where the climate matches; everywhere else the world stays vanilla.
 *
 * <p>Climate values (vanilla's bands, see the enums in {@code net.biome.api.climate}):
 * <ul>
 *   <li>Several values in one call (e.g. {@code continentalness(MID_INLAND, INLAND)}) = any of them.</li>
 *   <li>{@code Temperature.between(a, b)} = everything from {@code a} to {@code b}.</li>
 *   <li>{@code depth(-1.0F, 1.0F)} = surface and underground.</li>
 * </ul>
 * TerraBlender's {@code Temperature.COOL} is Biome API's {@link Temperature#COLD} (same numbers: -0.45 to -0.15).
 *
 * <p>{@code .overlay()} (Biome API 1.1.0) places the biomes the way TerraBlender did: a biome also wins
 * <i>around</i> its ranges, not only where every value is inside them. Without it these biomes would be about five
 * times rarer than with TerraBlender.
 *
 * <p>Each biome's region is in a {@code ...Region} file next to the biome, in {@code biomes_regions/}.
 * For a new biome, make that file and call it here.
 */
public final class ModBiomeRegions {
	private ModBiomeRegions() {
	}

	public static void register() {
		AppleGroveRegion.register();
		GoldenAppleOrchardRegion.register();
		FrostyAppleRegion.register();
		AncientAppleRegion.register();
		PrimordialAppleRegion.register();
	}
}
