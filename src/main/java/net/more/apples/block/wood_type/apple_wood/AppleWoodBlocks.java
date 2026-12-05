package net.more.apples.block.wood_type.apple_wood;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.*;
import net.more.apples.block.custom.AppleLeavesBlock;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeSaplingBlock;
import net.more.apples.MoreThanApples;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeSaplingBlock;
import net.more.apples.world.tree.ModSaplingGenerators;

import static net.more.apples.block.wood_type.helper.WoodBlockHelper.*;

public class AppleWoodBlocks {
    public static final Block APPLE_LOG = log("apple_log", Blocks.OAK_LOG);
    public static final Block APPLE_WOOD = log("apple_wood", Blocks.OAK_WOOD);
    public static final Block STRIPPED_APPLE_LOG = log("stripped_apple_log", Blocks.STRIPPED_OAK_LOG);
    public static final Block STRIPPED_APPLE_WOOD = log("stripped_apple_wood", Blocks.STRIPPED_OAK_WOOD);
    public static final Block APPLE_PLANKS = planks("apple_planks");

    public static final Block APPLE_LEAVES = leaves("apple_leaves", 0x77AB2F);
    public static final Block FRUIT_APPLE_LEAVES = leaves("fruit_apple_leaves", 0x77AB2F);
    public static final Block APPLE_SAPLING = sapling("apple_sapling", ModSaplingGenerators.APPLE);

    public static final Block GOLDEN_APPLE_LEAVES = leaves("golden_apple_leaves", 0xE6A96B);
    public static final Block FRUIT_GOLDEN_APPLE_LEAVES = leaves("fruit_golden_apple_leaves", 0xE6A96B);
    // Primordial Apple Tree: one of these grows the giant tree (oak sapling look for now)
    public static final Block PRIMORDIAL_APPLE_SAPLING = register("primordial_apple_sapling",
            PrimordialAppleTreeSaplingBlock::new, copy("primordial_apple_sapling", Blocks.OAK_SAPLING));
    public static final Block GOLDEN_APPLE_SAPLING = sapling("golden_apple_sapling", ModSaplingGenerators.GOLDEN_APPLE);

    // Mother Apple Tree: oak textures for now
    public static final Block MOTHER_APPLE_LEAVES = farLeaves("mother_apple_leaves");
    public static final Block PRIMORDIAL_APPLE_LEAVES = farLeaves("primordial_apple_leaves");
    public static final Block MOTHER_APPLE_SAPLING = register("mother_apple_sapling",
            MotherAppleTreeSaplingBlock::new, copy("mother_apple_sapling", Blocks.OAK_SAPLING));

    // Hollow Veil Apple Tree: oak textures for now
    public static final Block HOLLOW_VEIL_APPLE_LEAVES = farLeaves("hollow_veil_apple_leaves");
    public static final Block HOLLOW_VEIL_APPLE_SAPLING = register("hollow_veil_apple_sapling",
            net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeSaplingBlock::new,
            copy("hollow_veil_apple_sapling", Blocks.OAK_SAPLING));

    /** Leaves that live up to 23 blocks from wood (vanilla: 6), for the giant trees. Oak look. */
    private static Block farLeaves(String name) {
        return register(name, properties -> new AppleLeavesBlock(0.02f,
                        ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0x48B518), properties),
                copy(name, Blocks.OAK_LEAVES));
    }

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
