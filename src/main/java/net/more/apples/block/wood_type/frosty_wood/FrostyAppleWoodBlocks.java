package net.more.apples.block.wood_type.frosty_wood;

import net.minecraft.world.level.block.*;
import net.more.apples.MoreThanApples;
import net.more.apples.world.tree.ModSaplingGenerators;

import static net.more.apples.block.wood_type.helper.WoodBlockHelper.*;

public class FrostyAppleWoodBlocks {
    public static final Block FROSTY_APPLE_LOG = log("frosty_apple_log", Blocks.OAK_LOG);
    public static final Block FROSTY_APPLE_WOOD = log("frosty_apple_wood", Blocks.OAK_WOOD);
    public static final Block STRIPPED_FROSTY_APPLE_LOG = log("stripped_frosty_apple_log", Blocks.STRIPPED_OAK_LOG);
    public static final Block STRIPPED_FROSTY_APPLE_WOOD = log("stripped_frosty_apple_wood", Blocks.STRIPPED_OAK_WOOD);
    public static final Block FROSTY_APPLE_PLANKS = planks("frosty_apple_planks");

    public static final Block FROSTY_APPLE_LEAVES = leaves("frosty_apple_leaves", 0x85c0c8);
    public static final Block FRUIT_FROSTY_APPLE_LEAVES = leaves("fruit_frosty_apple_leaves", 0x85c0c8);
    public static final Block FROSTY_APPLE_SAPLING = sapling("frosty_apple_sapling", ModSaplingGenerators.FROSTY_APPLE);

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
