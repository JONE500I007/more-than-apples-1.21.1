package net.more.apples.block.wood_type.frosty_wood;

import net.minecraft.world.level.block.Block;
import net.more.apples.MoreThanApples;
import net.wooden.api.wood.WoodSet;

import static net.more.apples.block.wood_type.helper.WoodVariantHelper.*;

public class FrostyAppleWoodVariants {
    public static final Block FROSTY_APPLE_STAIRS = stairs("frosty_apple_stairs", FrostyAppleWoodBlocks.FROSTY_APPLE_PLANKS);
    public static final Block FROSTY_APPLE_SLAB = slab("frosty_apple_slab");
    public static final Block FROSTY_APPLE_BUTTON = button("frosty_apple_button");
    public static final Block FROSTY_APPLE_PRESSURE_PLATE = pressurePlate("frosty_apple_pressure_plate");
    public static final Block FROSTY_APPLE_FENCE = fence("frosty_apple_fence");
    public static final Block FROSTY_APPLE_FENCE_GATE = fenceGate("frosty_apple_fence_gate");
    public static final Block FROSTY_APPLE_DOOR = door("frosty_apple_door");
    public static final Block FROSTY_APPLE_TRAPDOOR = trapdoor("frosty_apple_trapdoor");

    public static final WoodSet FROSTY_APPLE_WOOD_SET = woodSet("frosty_apple",
            FrostyAppleWoodBlocks.FROSTY_APPLE_PLANKS, FrostyAppleWoodBlocks.STRIPPED_FROSTY_APPLE_LOG);
    public static final Block FROSTY_APPLE_STANDING_SIGN = FROSTY_APPLE_WOOD_SET.getSign();
    public static final Block FROSTY_APPLE_WALL_SIGN = FROSTY_APPLE_WOOD_SET.getWallSign();
    public static final Block FROSTY_APPLE_HANGING_SIGN_BLOCK = FROSTY_APPLE_WOOD_SET.getHangingSign();
    public static final Block FROSTY_APPLE_WALL_HANGING_SIGN = FROSTY_APPLE_WOOD_SET.getWallHangingSign();
    public static final Block FROSTY_APPLE_SHELF = FROSTY_APPLE_WOOD_SET.getShelf();

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
