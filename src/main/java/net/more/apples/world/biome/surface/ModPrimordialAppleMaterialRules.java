package net.more.apples.world.biome.surface;

import net.biome.api.surface.BiomeSurfaceRules;
import net.biome.api.surface.SurfaceRuleContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.Noises;
import net.more.apples.MoreThanApples;
import net.more.apples.world.biome.biomes_regions.primordial_apple_biome.PrimordialAppleBiome;

/** Ground of the Primordial Apple Biome, like the Mangrove Swamp: mud, with shallow puddles. */
public class ModPrimordialAppleMaterialRules {
    public static void register() {
        BiomeSurfaceRules.addOverworld(
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_surface"),
                ModPrimordialAppleMaterialRules::makeRule);
    }

    private static MaterialRule makeRule(SurfaceRuleContext context) {
        MaterialRule mud = MaterialRules.state(Blocks.MUD.defaultBlockState());
        MaterialRule puddles = MaterialRules.ifTrue(
                MaterialRules.yBlockCheck(VerticalAnchor.absolute(60), 0),
                MaterialRules.ifTrue(
                        MaterialRules.not(MaterialRules.yBlockCheck(VerticalAnchor.absolute(63), 0)),
                        MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SWAMP, 0.0),
                                MaterialRules.state(Blocks.WATER.defaultBlockState()))));

        // only the real surface, so cave floors stay stone
        return MaterialRules.ifTrue(context.isBiome(PrimordialAppleBiome.PRIMORDIAL_APPLE_BIOME),
                MaterialRules.ifTrue(MaterialRules.abovePreliminarySurface(), MaterialRules.sequence(
                        MaterialRules.ifTrue(context.onFloor(), MaterialRules.sequence(puddles, mud)),
                        MaterialRules.ifTrue(context.underFloor(), mud))));
    }
}
