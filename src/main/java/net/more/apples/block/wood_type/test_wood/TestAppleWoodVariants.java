package net.more.apples.block.wood_type.test_wood;

import net.minecraft.world.level.block.Block;
import net.more.apples.MoreThanApples;
import net.wooden.api.wood.WoodSet;

import static net.more.apples.block.wood_type.helper.WoodVariantHelper.*;

public class TestAppleWoodVariants {
    public static final Block TEST_APPLE_STAIRS = stairs("test_apple_stairs", TestAppleWoodBlocks.TEST_APPLE_PLANKS);
    public static final Block TEST_APPLE_SLAB = slab("test_apple_slab");
    public static final Block TEST_APPLE_BUTTON = button("test_apple_button");
    public static final Block TEST_APPLE_PRESSURE_PLATE = pressurePlate("test_apple_pressure_plate");
    public static final Block TEST_APPLE_FENCE = fence("test_apple_fence");
    public static final Block TEST_APPLE_FENCE_GATE = fenceGate("test_apple_fence_gate");
    public static final Block TEST_APPLE_DOOR = door("test_apple_door");
    public static final Block TEST_APPLE_TRAPDOOR = trapdoor("test_apple_trapdoor");

    public static final WoodSet TEST_APPLE_WOOD_SET = woodSet("test_apple",
            TestAppleWoodBlocks.TEST_APPLE_PLANKS, TestAppleWoodBlocks.STRIPPED_TEST_APPLE_LOG);
    public static final Block TEST_APPLE_STANDING_SIGN = TEST_APPLE_WOOD_SET.getSign();
    public static final Block TEST_APPLE_WALL_SIGN = TEST_APPLE_WOOD_SET.getWallSign();
    public static final Block TEST_APPLE_HANGING_SIGN_BLOCK = TEST_APPLE_WOOD_SET.getHangingSign();
    public static final Block TEST_APPLE_WALL_HANGING_SIGN = TEST_APPLE_WOOD_SET.getWallHangingSign();
    public static final Block TEST_APPLE_SHELF = TEST_APPLE_WOOD_SET.getShelf();

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
