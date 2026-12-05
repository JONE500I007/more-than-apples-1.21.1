package net.more.apples.block.wood_type.test_wood;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.more.apples.MoreThanApples;
import net.more.apples.particle.ModParticle;
import net.more.apples.world.tree.ModSaplingGenerators;

import static net.more.apples.block.wood_type.helper.WoodBlockHelper.*;

public class TestAppleWoodBlocks {
    public static final Block TEST_APPLE_LOG = log("test_apple_log", Blocks.OAK_LOG);
    public static final Block TEST_APPLE_WOOD = log("test_apple_wood", Blocks.OAK_WOOD);
    public static final Block STRIPPED_TEST_APPLE_LOG = log("stripped_test_apple_log", Blocks.STRIPPED_OAK_LOG);
    public static final Block STRIPPED_TEST_APPLE_WOOD = log("stripped_test_apple_wood", Blocks.STRIPPED_OAK_WOOD);
    public static final Block TEST_APPLE_PLANKS = planks("test_apple_planks");

    public static final Block TEST_APPLE_LEAVES = register("test_apple_leaves",
            properties -> new UntintedParticleLeavesBlock(0.05f, ModParticle.TEST_LEAVES_PARTICLE,
                    AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties),
            copy("test_apple_leaves", Blocks.OAK_LEAVES));
    public static final Block TEST_APPLE_SAPLING = sapling("test_apple_sapling", ModSaplingGenerators.TEST_APPLE);

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
