package net.more.apples.block.wood_type.apple_wood;

import net.minecraft.world.level.block.Block;
import net.more.apples.MoreThanApples;
import net.wooden.api.wood.WoodSet;

import static net.more.apples.block.wood_type.helper.WoodVariantHelper.*;

public class AppleWoodVariants {
    public static final Block APPLE_STAIRS = stairs("apple_stairs", AppleWoodBlocks.APPLE_PLANKS);
    public static final Block APPLE_SLAB = slab("apple_slab");
    public static final Block APPLE_BUTTON = button("apple_button");
    public static final Block APPLE_PRESSURE_PLATE = pressurePlate("apple_pressure_plate");
    public static final Block APPLE_FENCE = fence("apple_fence");
    public static final Block APPLE_FENCE_GATE = fenceGate("apple_fence_gate");
    public static final Block APPLE_DOOR = door("apple_door");
    public static final Block APPLE_TRAPDOOR = trapdoor("apple_trapdoor");

    public static final WoodSet APPLE_WOOD_SET = woodSet("apple",
            AppleWoodBlocks.APPLE_PLANKS, AppleWoodBlocks.STRIPPED_APPLE_LOG);
    public static final Block APPLE_STANDING_SIGN = APPLE_WOOD_SET.getSign();
    public static final Block APPLE_WALL_SIGN = APPLE_WOOD_SET.getWallSign();
    public static final Block APPLE_HANGING_SIGN_BLOCK = APPLE_WOOD_SET.getHangingSign();
    public static final Block APPLE_WALL_HANGING_SIGN = APPLE_WOOD_SET.getWallHangingSign();
    public static final Block APPLE_SHELF = APPLE_WOOD_SET.getShelf();

    public static void registerAppleWoodVariant() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
